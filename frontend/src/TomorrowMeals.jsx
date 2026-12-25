import "./tomorrow.css";
import useTomorrowPlan from "./useTomorrowPlan";
import { mealMeta } from "./api";

// Tomorrow's meals, shown under today's meals, with the skip button.
// Skipping must be done the day before so the kitchen does not waste food.
export default function TomorrowMeals() {
  const { plan, error, toggle } = useTomorrowPlan();

  if (!plan) {
    return error ? <p className="empty">{error}</p> : null;
  }

  const dateLabel = new Date(plan.date + "T00:00:00").toLocaleDateString("en-IN", {
    weekday: "long", day: "numeric", month: "short",
  });

  return (
    <section className="tomorrow">
      <div className="tomorrow-head">
        <h2>Tomorrow's meals</h2>
        <span className="for-pill">FOR TOMORROW · {dateLabel}</span>
      </div>
      <p className="time">
        Not eating tomorrow? Skip the meal today, so the mess cooks only what is needed and no food is wasted.
      </p>

      {plan.open ? (
        <div className="tomorrow-note">
          ⏰ You can skip tomorrow's meals until <strong>{plan.cutoffLabel}</strong>. After that the list is locked.
        </div>
      ) : (
        <div className="tomorrow-note closed">
          🔒 Skipping for tomorrow is closed (it closed at {plan.cutoffLabel.replace(" today", "")}).
          Please talk to the mess staff if you need a change.
        </div>
      )}

      {error && <p className="field-error">{error}</p>}

      {plan.meals.length === 0 ? (
        <p className="empty">Tomorrow's menu has not been added yet.</p>
      ) : (
        <div className="tomorrow-grid">
          {plan.meals.map((m) => {
            const meta = mealMeta[m.mealType];
            return (
              <div key={m.id} className={`tmeal ${m.skipped ? "is-skipped" : ""}`}>
                <div className="meal-head">
                  <span className="meal-icon">{meta.icon}</span>
                  <div>
                    <h3>
                      {meta.label} {m.special && <span className="special-badge">⭐ Special</span>}
                    </h3>
                    <p className="time">{meta.time} · tomorrow</p>
                  </div>
                </div>

                <ul className="items">
                  {m.items.split(",").map((item) => item.trim()).map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>

                <button
                  className={`skip-tomorrow ${m.skipped ? "undo" : ""}`}
                  disabled={!plan.open}
                  onClick={() => toggle(m)}
                >
                  {m.skipped
                    ? (plan.open ? "✓ Skipped · Tap to undo" : "✓ Skipped")
                    : `Skip tomorrow's ${meta.label.toLowerCase()}`}
                </button>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
