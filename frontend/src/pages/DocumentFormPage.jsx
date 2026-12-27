/*
 * [폴더] pages : 주소 하나에 보이는 화면 하나
 * [역할] 지출결의서 작성 화면 (주소: /documents/new)
 */
import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { get, post } from "../api/client";
import { formatMoney } from "../utils/format";
import { trackEvent } from "../utils/analytics";

// [역할] 입력한 값을 기억하고 입력 칸을 그림
export default function DocumentFormPage() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    title: "",
    budgetId: "",
    amount: "",
    expenseDate: "",
    purpose: "",
  });

  const [budgets, setBudgets] = useState([]);
  const [errorMessage, setErrorMessage] = useState("");
  const [saving, setSaving] = useState(false);

  // [역할] 처음 나타날 때 한 번: 고를 수 있는 예산 목록을 가져옴
  useEffect(() => {
    get("/api/budgets?year=2026&quarter=4")
      .then((data) => setBudgets(data))
      .catch((error) => setErrorMessage(error.message));
  }, []);

  // [역할] 처음 나타날 때 한 번: GA4에 "작성 화면을 열었음"을 기록함
  useEffect(() => {
    trackEvent("expense_form_open");
  }, []);

  // [역할] 글자를 칠 때마다 그 칸의 값만 바꿈. 입력 칸 5개가 함께 씀
  function handleChange(event) {

    const { name, value } = event.target;

    setForm({ ...form, [name]: value });
  }

  // [역할] 저장하고, 상신 버튼이었다면 상신까지 한 뒤 상세 화면으로 이동. 상신만 실패해도 이미 저장된 문서로 이동해서 문서가 또 만들어지지 않음
  async function save(shouldSubmit) {

    setErrorMessage("");
    setSaving(true);
    try {
      const saved = await post("/api/documents", form);
      let submitError = "";
      if (shouldSubmit) {
        try {
          await post(`/api/documents/${saved.id}/submit`);
          trackEvent("expense_submit_success");
        } catch (error) {
          submitError = error.message;
          trackEvent("expense_submit_fail", {
            reason: error.code ?? "NETWORK",
          });
        }
      }

      navigate(`/documents/${saved.id}`, {
        state: { errorMessage: submitError },
      });
    } catch (error) {
      if (shouldSubmit) {
        trackEvent("expense_submit_fail", { reason: error.code ?? "NETWORK" });
      }
      setErrorMessage(error.message);
      setSaving(false);
    }
  }

  const selectedBudget = budgets.find(
    (budget) => budget.id === Number(form.budgetId),
  );

  return (
    <>
      <h1>지출결의서 작성</h1>
      <form className="form-card">
        <label htmlFor="title">제목</label>
        <input
          id="title"
          name="title"
          maxLength={100}
          value={form.title}
          onChange={handleChange}
        />

        <label htmlFor="budgetId">예산</label>
        <select
          id="budgetId"
          name="budgetId"
          value={form.budgetId}
          onChange={handleChange}
        >
          <option value="">예산을 선택해주세요</option>
          {budgets.map((budget) => (
            <option key={budget.id} value={budget.id}>
              {budget.projectName} · {budget.categoryName}
            </option>
          ))}
        </select>
        {selectedBudget && (
          <p className="hint">
            사용 가능액 {formatMoney(selectedBudget.availableAmount)}
          </p>
        )}

        <div className="form-row">
          <div>
            <label htmlFor="amount">금액(원)</label>
            <input
              id="amount"
              name="amount"
              type="number"
              min="1"
              value={form.amount}
              onChange={handleChange}
            />
          </div>
          <div>
            <label htmlFor="expenseDate">지출일</label>
            <input
              id="expenseDate"
              name="expenseDate"
              type="date"
              value={form.expenseDate}
              onChange={handleChange}
            />
          </div>
        </div>

        <label htmlFor="purpose">목적</label>
        <textarea
          id="purpose"
          name="purpose"
          maxLength={500}
          value={form.purpose}
          onChange={handleChange}
        />

        {errorMessage && (
          <p className="error" role="alert">
            {errorMessage}
          </p>
        )}

        <div className="form-actions">
          <button
            type="button"
            className="secondary"
            disabled={saving}
            onClick={() => save(false)}
          >
            임시 저장
          </button>
          <button type="button" disabled={saving} onClick={() => save(true)}>
            {saving ? "처리 중..." : "상신"}
          </button>
        </div>
      </form>
    </>
  );
}
