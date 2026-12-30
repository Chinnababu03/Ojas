-- ============================================================================
-- Ojas v2 — Finora Read-Only KPI RPC inside isolated `ojas` schema
-- Supports range filters: current_month, last_month, 6m, 12m, all
-- Uses native Supabase Auth `(SELECT auth.uid())` directly — ZERO Clerk,
-- ZERO changes to `public` or `sanctuary`.
-- Returns ONLY aggregated key KPIs:
--   netWorth, assets, liabilities, income, totalExpense, savings,
--   savingsRatePct, creditSpends, creditLimit, creditUtilizationPct
-- ============================================================================

CREATE OR REPLACE FUNCTION ojas.get_finora_kpis(
    p_range TEXT DEFAULT 'current_month'
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
STABLE
SET search_path = ''
AS $$
DECLARE
    v_uid            UUID := (SELECT auth.uid());
    v_range          TEXT := lower(btrim(coalesce(p_range, 'current_month')));
    v_start_month    TEXT;
    v_end_month      TEXT;
    v_curr_month     TEXT := to_char((now() AT TIME ZONE 'Asia/Kolkata')::date, 'YYYY-MM');
    v_prev_month     TEXT := to_char(((now() AT TIME ZONE 'Asia/Kolkata')::date - INTERVAL '1 month')::date, 'YYYY-MM');
    v_has_finora     BOOLEAN := FALSE;

    v_income_rec     NUMERIC := 0;
    v_income_exp     NUMERIC := 0;
    v_income_tx      NUMERIC := 0;
    v_income         NUMERIC := 0;
    v_tx_expense     NUMERIC := 0;
    v_cc_spend       NUMERIC := 0;
    v_debit_spend    NUMERIC := 0;
    v_fixed_paid     NUMERIC := 0;
    v_total_expense  NUMERIC := 0;
    v_savings        NUMERIC := 0;
    v_save_rate      NUMERIC := 0;

    v_assets_tbl     NUMERIC := 0;
    v_inv_cur        NUMERIC := 0;
    v_epf_ppf        NUMERIC := 0;
    v_loan_out       NUMERIC := 0;
    v_liab_other     NUMERIC := 0;
    v_est_id         UUID;
    v_est_debt_tot   NUMERIC := 0;
    v_card_est_out   NUMERIC := 0;
    v_card_limit     NUMERIC := 0;
    v_card_out       NUMERIC := 0;
    v_card_util      NUMERIC := 0;

    v_nw_date        DATE;
    v_nw_assets      NUMERIC := 0;
    v_nw_liabs       NUMERIC := 0;
    v_nw_val         NUMERIC := 0;
BEGIN
    IF v_uid IS NULL THEN
        RETURN jsonb_build_object('linked', FALSE, 'range', v_range);
    END IF;

    IF v_range NOT IN ('current_month', 'last_month', '6m', '12m', 'all') THEN
        v_range := 'current_month';
    END IF;

    CASE v_range
        WHEN 'current_month' THEN
            v_start_month := v_curr_month;
            v_end_month   := v_curr_month;
        WHEN 'last_month' THEN
            v_start_month := v_prev_month;
            v_end_month   := v_prev_month;
        WHEN '6m' THEN
            v_start_month := to_char(((now() AT TIME ZONE 'Asia/Kolkata')::date - INTERVAL '5 months')::date, 'YYYY-MM');
            v_end_month   := v_curr_month;
        WHEN '12m' THEN
            v_start_month := to_char(((now() AT TIME ZONE 'Asia/Kolkata')::date - INTERVAL '11 months')::date, 'YYYY-MM');
            v_end_month   := v_curr_month;
        ELSE
            v_start_month := '1900-01';
            v_end_month   := '2999-12';
    END CASE;

    -- Check if the signed-in Supabase user has Finora data in public.*
    IF to_regclass('public.transactions') IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.transactions WHERE user_id = v_uid
            UNION ALL
            SELECT 1 FROM public.assets WHERE user_id = v_uid
            UNION ALL
            SELECT 1 FROM public.monthly_incomes WHERE user_id = v_uid
            UNION ALL
            SELECT 1 FROM public.accounts WHERE user_id = v_uid
            LIMIT 1
        ) INTO v_has_finora;
    END IF;

    IF NOT v_has_finora THEN
        RETURN jsonb_build_object('linked', FALSE, 'range', v_range);
    END IF;

    -- Monthly incomes in range
    SELECT
        coalesce(sum(mi.expected_amount), 0),
        coalesce(sum(mi.received_amount), 0)
      INTO v_income_exp, v_income_rec
      FROM public.monthly_incomes mi
     WHERE mi.user_id = v_uid
       AND mi.month BETWEEN v_start_month AND v_end_month;

    -- Transactions (Income, Expenses, Credit Card vs Debit) in range
    SELECT
        coalesce(sum(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END), 0),
        coalesce(sum(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0),
        coalesce(sum(CASE WHEN t.type = 'EXPENSE' AND lower(coalesce(acc.account_type, '')) = 'credit_card' THEN t.amount ELSE 0 END), 0),
        coalesce(sum(CASE WHEN t.type = 'EXPENSE' AND lower(coalesce(acc.account_type, '')) <> 'credit_card' THEN t.amount ELSE 0 END), 0)
      INTO v_income_tx, v_tx_expense, v_cc_spend, v_debit_spend
      FROM public.transactions t
      LEFT JOIN LATERAL (
          SELECT a.account_type
            FROM public.accounts a
           WHERE a.user_id = v_uid
             AND (
                 lower(btrim(a.name)) = lower(btrim(coalesce(t.account, '')))
                 OR (nullif(btrim(a.ledger_alias), '') IS NOT NULL AND lower(btrim(a.ledger_alias)) = lower(btrim(coalesce(t.account, ''))))
             )
           LIMIT 1
      ) acc ON TRUE
     WHERE t.user_id = v_uid
       AND coalesce(nullif(btrim(t.billing_month), ''), to_char(t.txn_date, 'YYYY-MM'))
           BETWEEN v_start_month AND v_end_month;

    -- Paid fixed & debt bills (excluding CC_REFERENCE to prevent double-counting)
    SELECT coalesce(
        sum(
            CASE
                WHEN upper(coalesce(bp.bill_group, '')) IN ('FIXED', 'DEBT')
                     AND (coalesce(bp.is_paid, FALSE) OR upper(coalesce(bp.status, '')) = 'PAID')
                    THEN coalesce(nullif(bp.paid_amount, 0), bp.amount, 0)
                ELSE 0
            END
        ),
        0
    )
      INTO v_fixed_paid
      FROM public.estimate_bill_payments bp
     WHERE bp.user_id = v_uid
       AND bp.month BETWEEN v_start_month AND v_end_month;

    v_income := CASE
        WHEN v_income_rec > 0 THEN v_income_rec
        WHEN v_income_exp > 0 THEN v_income_exp
        ELSE v_income_tx
    END;

    v_total_expense := CASE
        WHEN v_debit_spend > 0 THEN v_debit_spend
        ELSE v_cc_spend + v_fixed_paid
    END;

    v_savings := v_income - v_total_expense;
    v_save_rate := CASE
        WHEN v_income > 0 THEN round((v_savings / v_income) * 100, 1)
        ELSE 0
    END;

    -- Point-in-time Assets, Investments, EPF/PPF, Loans, Liabilities, Credit Cards
    SELECT coalesce(sum(a.current_value), 0)
      INTO v_assets_tbl
      FROM public.assets a
     WHERE a.user_id = v_uid;

    SELECT coalesce(ins.current_value, 0)
      INTO v_inv_cur
      FROM public.investment_snapshots ins
     WHERE ins.user_id = v_uid
     ORDER BY ins.as_of_date DESC, ins.created_at DESC
     LIMIT 1;
    v_inv_cur := coalesce(v_inv_cur, 0);

    SELECT coalesce(sum(sp.base_balance) FILTER (WHERE upper(coalesce(sp.policy_type, '')) IN ('EPF', 'PPF')), 0)
      INTO v_epf_ppf
      FROM public.savings_policies sp
     WHERE sp.user_id = v_uid;

    SELECT coalesce(sum(l.outstanding_balance), 0)
      INTO v_loan_out
      FROM public.loans l
     WHERE l.user_id = v_uid;

    SELECT coalesce(sum(lb.current_balance), 0)
      INTO v_liab_other
      FROM public.liabilities lb
     WHERE lb.user_id = v_uid;

    SELECT me.id
      INTO v_est_id
      FROM public.monthly_estimates me
     WHERE me.user_id = v_uid
       AND me.month <= v_end_month
     ORDER BY me.month DESC, me.created_at DESC
     LIMIT 1;

    IF v_est_id IS NOT NULL THEN
        SELECT coalesce(sum(ecc.total_outstanding), 0)
          INTO v_card_est_out
          FROM public.estimate_credit_cards ecc
         WHERE ecc.user_id = v_uid
           AND ecc.estimate_id = v_est_id;

        SELECT coalesce(sum(ed.total_debt), 0)
          INTO v_est_debt_tot
          FROM public.estimate_debts ed
         WHERE ed.user_id = v_uid
           AND ed.estimate_id = v_est_id;
    END IF;

    SELECT coalesce(sum(grp_limit), 0)
      INTO v_card_limit
      FROM (
          SELECT CASE
              WHEN bool_or(nullif(btrim(a.shared_limit_group), '') IS NOT NULL)
                  THEN max(coalesce(a.credit_limit, 0))
              ELSE sum(coalesce(a.credit_limit, 0))
          END AS grp_limit
            FROM public.accounts a
           WHERE a.user_id = v_uid
             AND lower(coalesce(a.account_type, '')) = 'credit_card'
           GROUP BY coalesce(nullif(btrim(a.shared_limit_group), ''), a.id::text)
      ) cc_limits;

    v_card_out := greatest(v_card_est_out, v_cc_spend);
    v_card_util := CASE
        WHEN v_card_limit > 0 THEN round((v_card_out / v_card_limit) * 100, 1)
        ELSE 0
    END;

    SELECT nw.snapshot_date, coalesce(nw.total_assets, 0), coalesce(nw.total_liabilities, 0), coalesce(nw.net_worth, 0)
      INTO v_nw_date, v_nw_assets, v_nw_liabs, v_nw_val
      FROM public.net_worth_snapshots nw
     WHERE nw.user_id = v_uid
     ORDER BY nw.snapshot_date DESC
     LIMIT 1;

    IF v_nw_date IS NULL THEN
        v_nw_assets := v_assets_tbl + v_inv_cur + v_epf_ppf;
        v_nw_liabs  := v_loan_out + v_liab_other + v_est_debt_tot + v_card_out;
        v_nw_val    := v_nw_assets - v_nw_liabs;
    END IF;

    RETURN jsonb_build_object(
        'linked', TRUE,
        'range', v_range,
        'netWorth', v_nw_val,
        'assets', v_nw_assets,
        'liabilities', v_nw_liabs,
        'income', v_income,
        'totalExpense', v_total_expense,
        'savings', v_savings,
        'savingsRatePct', v_save_rate,
        'creditSpends', v_cc_spend,
        'creditLimit', v_card_limit,
        'creditUtilizationPct', v_card_util
    );
END;
$$;

REVOKE ALL ON FUNCTION ojas.get_finora_kpis(TEXT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION ojas.get_finora_kpis(TEXT) TO authenticated;
