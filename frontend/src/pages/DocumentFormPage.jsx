import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { get, post } from "../api/client";
import { formatMoney } from "../utils/format";
import { trackEvent } from "../utils/analytics";

// 지출결의서 작성 화면 (주소: /documents/new)
// ★ 1 ~ ★ 4 자리에 직접 코드를 씁니다. return 안의 화면은 완성되어 있습니다.
export default function DocumentFormPage() {
  const navigate = useNavigate(); // 다른 주소로 보내는 함수를 받아 둠

  // ★ 1: state 네 개 (form, budgets, errorMessage, saving)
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

  // ★ 2: 화면이 처음 나타날 때 예산 목록 가져오기 (useEffect)
  useEffect(() => {
    get("/api/budgets?year=2026&quarter=4")
      .then((data) => setBudgets(data))
      .catch((error) => setErrorMessage(error.message));
  }, []);

  useEffect(() => {
    trackEvent("expense_form_open");
  }, []);

  // 입력칸 5개가 함께 쓰는 함수. 글자를 칠 때마다 실행됨
  function handleChange(event) {
    // ★ 3: 바뀐 칸 하나만 새 값으로 바꾸기
    const { name, value } = event.target; // event.target은 사용자가 글자를 친 입력창을 의미
    // const name = event.target.name;     // "title"
    // const value = event.target.value;   // "회식"
    // 원래 두줄로 작성할 것을 한줄로 줄인 것
    // 즉, name과 value를 꺼내 같은 이름의 변수에 담아 줘 라는 의미다. 결국, 변수 두개가 생김
    setForm({ ...form, [name]: value });
  }

  // 버튼을 누르면 실행. shouldSubmit: true면 상신까지, false면 임시 저장만
  async function save(shouldSubmit) {
    // ★ 4: 작성 → (필요하면) 상신 → 내 문서로 이동
    setErrorMessage("");
    setSaving(true);
    try {
      const saved = await post("/api/documents", form);
      let submitError = ""; // 상신이 실패하면 메시지를 담을 변수. 값이 바뀌므로 const가 아니라 let
      if (shouldSubmit) {
        try {
          await post(`/api/documents/${saved.id}/submit`);
          trackEvent("expense_submit_success");
        } catch (error) {
          submitError = error.message; // 상신만 실패: 문서는 이미 만들어졌으니 멈추지 않고 메시지만 기억
          trackEvent("expense_submit_fail", {
            reason: error.code ?? "NETWORK",
          });
        }
      }
      // 방금 만든 문서의 상세 화면으로 이동. 두 번째 값(state)은 다음 화면에 건네주는 쪽지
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

  // 지금 고른 예산. 목록에서 id가 같은 것 하나를 찾음 (아직 안 골랐으면 undefined)
  // 고른 값(form.budgetId)은 글자라서 Number()로 숫자로 바꿔 비교
  const selectedBudget = budgets.find(
    (budget) => budget.id === Number(form.budgetId),
  );

  // ===== 여기부터는 화면. 고치지 않아도 됩니다 =====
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
