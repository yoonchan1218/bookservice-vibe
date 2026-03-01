function toInteger(value, fallback) {
    const number = Number(value);
    if (!Number.isInteger(number)) {
        return fallback;
    }
    return number;
}

function dayFromButton(button) {
    const dayText = button.getAttribute("data-day");
    if (!dayText) {
        return null;
    }
    const day = Number(dayText);
    if (!Number.isInteger(day) || day < 1) {
        return null;
    }
    return day;
}

export function bindStatsFilter(onSubmit, onSelectCurrentMonth) {
    const form = document.getElementById("statsFilterForm");
    const currentMonthButton = document.getElementById("currentMonthButton");
    if (!form) {
        return;
    }

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        const year = toInteger(form.year.value, new Date().getFullYear());
        const month = toInteger(form.month.value, new Date().getMonth() + 1);
        onSubmit({year, month});
    });

    if (currentMonthButton) {
        currentMonthButton.addEventListener("click", () => {
            onSelectCurrentMonth();
        });
    }
}

export function bindYearFlow(onShiftYear, onSelectCurrentYear) {
    const nav = document.getElementById("yearFlowNav");
    const currentYearButton = document.getElementById("currentYearButton");

    if (nav) {
        nav.addEventListener("click", (event) => {
            const target = event.target;
            if (!(target instanceof HTMLElement)) {
                return;
            }
            const shiftText = target.getAttribute("data-year-shift");
            if (!shiftText) {
                return;
            }
            const shift = Number(shiftText);
            if (!Number.isInteger(shift) || shift === 0) {
                return;
            }
            onShiftYear(shift);
        });
    }

    if (currentYearButton) {
        currentYearButton.addEventListener("click", () => {
            onSelectCurrentYear();
        });
    }
}

export function bindCalendarNavigation(onShiftMonth) {
    const nav = document.getElementById("calendarMonthNav");
    if (!nav) {
        return;
    }

    nav.addEventListener("click", (event) => {
        const target = event.target;
        if (!(target instanceof HTMLElement)) {
            return;
        }
        const shiftText = target.getAttribute("data-shift");
        if (!shiftText) {
            return;
        }
        const shift = Number(shiftText);
        if (!Number.isInteger(shift) || shift === 0) {
            return;
        }
        onShiftMonth(shift);
    });
}

export function bindCalendarDaySelect(onSelectDay) {
    const grid = document.getElementById("calendarGrid");
    if (!grid) {
        return;
    }

    grid.addEventListener("click", (event) => {
        const target = event.target;
        if (!(target instanceof HTMLElement)) {
            return;
        }

        const dayButton = target.closest("button.calendar-day");
        if (!(dayButton instanceof HTMLButtonElement)) {
            return;
        }

        const day = dayFromButton(dayButton);
        if (day == null) {
            return;
        }
        onSelectDay(day);
    });

    grid.addEventListener("keydown", (event) => {
        const target = event.target;
        if (!(target instanceof HTMLButtonElement) || !target.classList.contains("calendar-day")) {
            return;
        }

        const day = dayFromButton(target);
        if (day == null) {
            return;
        }

        const maxDay = Math.max(
            1,
            ...Array.from(grid.querySelectorAll("button.calendar-day"))
                .map((button) => dayFromButton(button))
                .filter((value) => value != null)
        );

        let nextDay = null;
        switch (event.key) {
            case "ArrowLeft":
                nextDay = Math.max(1, day - 1);
                break;
            case "ArrowRight":
                nextDay = Math.min(maxDay, day + 1);
                break;
            case "ArrowUp":
                nextDay = Math.max(1, day - 7);
                break;
            case "ArrowDown":
                nextDay = Math.min(maxDay, day + 7);
                break;
            case "Home":
                nextDay = 1;
                break;
            case "End":
                nextDay = maxDay;
                break;
            default:
                break;
        }

        if (nextDay == null || nextDay === day) {
            return;
        }

        event.preventDefault();
        onSelectDay(nextDay);
        const nextButton = grid.querySelector(`button.calendar-day[data-day="${nextDay}"]`);
        if (nextButton instanceof HTMLButtonElement) {
            nextButton.focus();
        }
    });
}

export function bindStatsRetry(onRetry) {
    const retryButton = document.getElementById("statsRetryButton");
    if (!retryButton) {
        return;
    }
    retryButton.addEventListener("click", () => {
        onRetry();
    });
}
