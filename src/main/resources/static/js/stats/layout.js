const MONTH_LABELS = ["1월", "2월", "3월", "4월", "5월", "6월", "7월", "8월", "9월", "10월", "11월", "12월"];
const WEEKDAY_LABELS = ["일", "월", "화", "수", "목", "금", "토"];

const CATEGORY_LABELS = {
    DEVELOPMENT: "개발",
    CS: "CS",
    BIOTECH: "생명공학",
    ESSAY: "일반·에세이",
    OTHER: "기타"
};

const SKELETON_TEXT_IDS = [
    "totalCompletedBooks",
    "challengeTargetBooks",
    "challengeProgressText",
    "activeReadingDays",
    "currentStreakDays",
    "bestStreakDays",
    "calendarSummary",
    "calendarDetailHint",
    "calendarDetailSessions",
    "calendarDetailPages",
    "calendarDetailMinutes",
    "monthlyCompareHint",
    "categoryCompareHint"
];

function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR");
}

function toMonthLabel(month) {
    const index = Number(month) - 1;
    if (index < 0 || index >= MONTH_LABELS.length) {
        return "-";
    }
    return MONTH_LABELS[index];
}

function setText(id, text) {
    const target = document.getElementById(id);
    if (target) {
        target.textContent = text;
    }
}

function setHidden(id, hidden) {
    const target = document.getElementById(id);
    if (target) {
        target.hidden = hidden;
    }
}

function setAttribute(id, name, value) {
    const target = document.getElementById(id);
    if (target) {
        target.setAttribute(name, value);
    }
}

function toggleClass(id, className, enabled) {
    const target = document.getElementById(id);
    if (target) {
        target.classList.toggle(className, enabled);
    }
}

function setLoadingMode(loading) {
    const root = document.getElementById("statsPage");
    if (root) {
        root.classList.toggle("is-loading", loading);
        root.setAttribute("aria-busy", loading ? "true" : "false");
    }
}

function setErrorPanel(visible, message = "") {
    setHidden("statsErrorPanel", !visible);
    if (visible) {
        setText("statsErrorMessage", message);
    }
}

function setSkeletonTextMode(enabled) {
    SKELETON_TEXT_IDS.forEach((id) => {
        toggleClass(id, "skeleton-text", enabled);
    });
    toggleClass("challengeProgressBar", "skeleton-fill", enabled);
}

function formatDateTitle(year, month, day) {
    const date = new Date(year, month - 1, day);
    const weekDay = WEEKDAY_LABELS[date.getDay()] || "";
    return `${year}년 ${toMonthLabel(month)} ${day}일 (${weekDay})`;
}

function normalizeProgressRate(value) {
    const rate = Number(value || 0);
    if (!Number.isFinite(rate)) {
        return 0;
    }
    return Math.max(0, Math.min(rate, 999));
}

function categoryLabel(category) {
    if (!category) {
        return "기타";
    }
    return CATEGORY_LABELS[category] || category;
}

function monthlyCountMap(rows) {
    const map = new Map();
    (Array.isArray(rows) ? rows : []).forEach((row) => {
        const month = Number(row?.month || 0);
        if (month < 1 || month > 12) {
            return;
        }
        map.set(month, Number(row?.completedBooks || 0));
    });
    return map;
}

function categoryCountMap(rows) {
    const map = new Map();
    (Array.isArray(rows) ? rows : []).forEach((row) => {
        const category = String(row?.category || "OTHER");
        map.set(category, Number(row?.completedBooks || 0));
    });
    return map;
}

function deltaClass(delta) {
    if (delta > 0) {
        return "is-positive";
    }
    if (delta < 0) {
        return "is-negative";
    }
    return "is-neutral";
}

function deltaText(delta) {
    if (delta > 0) {
        return `+${formatNumber(delta)}`;
    }
    if (delta < 0) {
        return `-${formatNumber(Math.abs(delta))}`;
    }
    return "0";
}

function renderMonthlySkeleton() {
    const chart = document.getElementById("monthlyChart");
    if (!chart) {
        return;
    }
    chart.innerHTML = Array.from({length: 12}).map((_, index) => {
        const height = 25 + (index % 5) * 12;
        return `
            <div class="monthly-bar">
                <div class="monthly-bar-track">
                    <div class="monthly-bar-fill skeleton-fill" style="height:${height}%"></div>
                </div>
                <div class="monthly-meta">
                    <strong class="skeleton-text">000</strong>
                    <span class="delta-chip is-neutral skeleton-text">0</span>
                    <span class="skeleton-text">0월</span>
                </div>
            </div>
        `;
    }).join("");
    setText("monthlyChartA11y", "월별 완독 차트 로딩 중입니다.");
}

function renderCategorySkeleton() {
    const container = document.getElementById("categoryChart");
    if (!container) {
        return;
    }
    container.innerHTML = Array.from({length: 5}).map((_, index) => {
        const width = 30 + (index % 4) * 15;
        return `
            <div class="category-item">
                <div class="category-meta">
                    <strong class="skeleton-text">카테고리</strong>
                    <span class="skeleton-text">00권 · 0.0%</span>
                </div>
                <div class="category-track">
                    <div class="category-fill skeleton-fill" style="width:${width}%"></div>
                </div>
            </div>
        `;
    }).join("");
    setText("categoryChartA11y", "카테고리 비율 차트 로딩 중입니다.");
}

function renderMonthlyChart(rows, previousRows) {
    const chart = document.getElementById("monthlyChart");
    if (!chart) {
        return;
    }

    const data = Array.isArray(rows) ? rows : [];
    const previousMap = monthlyCountMap(previousRows);
    const maxCount = Math.max(1, ...data.map((row) => Number(row.completedBooks || 0)));

    chart.innerHTML = data.map((row) => {
        const month = Number(row.month || 0);
        const completedBooks = Number(row.completedBooks || 0);
        const previousBooks = Number(previousMap.get(month) || 0);
        const delta = completedBooks - previousBooks;
        const heightPercent = Math.min(100, Math.round((completedBooks / maxCount) * 100));
        return `
            <div class="monthly-bar">
                <div class="monthly-bar-track">
                    <div class="monthly-bar-fill" style="height:${heightPercent}%"></div>
                </div>
                <div class="monthly-meta">
                    <strong>${formatNumber(completedBooks)}</strong>
                    <span class="delta-chip ${deltaClass(delta)}">전년 ${deltaText(delta)}</span>
                    <span>${toMonthLabel(month)}</span>
                </div>
            </div>
        `;
    }).join("");

    const summaryText = data
        .map((row) => `${toMonthLabel(row.month)} ${formatNumber(row.completedBooks || 0)}권`)
        .join(", ");
    setText("monthlyChartA11y", summaryText ? `월별 완독 현황: ${summaryText}` : "월별 완독 데이터가 없습니다.");
}

function renderCategoryChart(rows, previousRows) {
    const container = document.getElementById("categoryChart");
    if (!container) {
        return;
    }

    const data = Array.isArray(rows) ? rows : [];
    const previousMap = categoryCountMap(previousRows);
    if (data.length === 0) {
        container.innerHTML = `<p class="muted">카테고리 통계가 없습니다.</p>`;
        setText("categoryChartA11y", "카테고리 통계 데이터가 없습니다.");
        return;
    }

    container.innerHTML = data.map((row) => {
        const ratio = Number(row.ratio || 0);
        const width = Math.max(0, Math.min(100, ratio));
        const current = Number(row.completedBooks || 0);
        const previous = Number(previousMap.get(String(row.category || "OTHER")) || 0);
        const delta = current - previous;
        return `
            <div class="category-item">
                <div class="category-meta">
                    <strong>${categoryLabel(row.category)}</strong>
                    <span>
                        ${formatNumber(current)}권 · ${ratio.toFixed(1)}%
                        <span class="delta-chip category-delta ${deltaClass(delta)}">전년 ${deltaText(delta)}</span>
                    </span>
                </div>
                <div class="category-track">
                    <div class="category-fill" style="width:${width}%"></div>
                </div>
            </div>
        `;
    }).join("");

    const summaryText = data
        .map((row) => `${categoryLabel(row.category)} ${formatNumber(row.completedBooks || 0)}권 ${Number(row.ratio || 0).toFixed(1)}%`)
        .join(", ");
    setText("categoryChartA11y", summaryText ? `카테고리 비율: ${summaryText}` : "카테고리 통계 데이터가 없습니다.");
}

function intensityClass(sessionCount) {
    if (sessionCount >= 3) {
        return "is-high";
    }
    if (sessionCount >= 2) {
        return "is-medium";
    }
    if (sessionCount >= 1) {
        return "is-low";
    }
    return "is-none";
}

export function renderStatsLoading() {
    setLoadingMode(true);
    setErrorPanel(false);
    setSkeletonTextMode(true);
    setText("statsState", "통계 데이터를 불러오는 중입니다...");
    setHidden("statsEmptyGuide", true);
    setHidden("challengeAchievementBadge", true);
    setText("totalCompletedBooks", "000권");
    setText("challengeTargetBooks", "000권");
    setText("challengeProgressText", "000.0% (000 / 000)");
    setText("activeReadingDays", "000");
    setText("currentStreakDays", "000");
    setText("bestStreakDays", "000");
    setText("calendarSummary", "로딩 중");
    setText("calendarDetailTitle", "일자별 상세");
    setText("calendarDetailHint", "선택 데이터 로딩 중");
    setText("calendarDetailSessions", "000");
    setText("calendarDetailPages", "000p");
    setText("calendarDetailMinutes", "000분");
    setText("monthlyCompareHint", "전년 대비 증감을 계산하는 중입니다...");
    setText("categoryCompareHint", "전년 대비 증감을 계산하는 중입니다...");
    setAttribute("challengeProgressBar", "aria-valuenow", "0");
    setAttribute("challengeProgressBar", "aria-valuetext", "진행률 로딩 중");
    renderMonthlySkeleton();
    renderCategorySkeleton();
}

export function renderStatsOverview(overview, previousOverview) {
    setLoadingMode(false);
    setErrorPanel(false);
    setSkeletonTextMode(false);

    const completed = Number(overview?.totalCompletedBooks || 0);
    const target = Number(overview?.challengeTargetBooks || 0);
    const progressRate = normalizeProgressRate(overview?.challengeProgressRate);
    const progressDisplay = Math.min(progressRate, 100);
    const overTargetCount = Math.max(0, completed - target);
    const activeReadingDays = Number(overview?.activeReadingDays || 0);
    const hasMonthlyData = (overview?.monthlyReadings || []).some((row) => Number(row?.completedBooks || 0) > 0);
    const hasCategoryData = (overview?.categoryRatios || []).some((row) => Number(row?.completedBooks || 0) > 0);
    const hasMeaningfulData = completed > 0 || activeReadingDays > 0 || hasMonthlyData || hasCategoryData;

    setText("totalCompletedBooks", `${formatNumber(completed)}권`);
    setText("challengeTargetBooks", `${formatNumber(target)}권`);
    setText("challengeProgressText", `${progressRate.toFixed(1)}% (${formatNumber(completed)} / ${formatNumber(target)})`);
    setText("activeReadingDays", formatNumber(activeReadingDays));
    setText("currentStreakDays", formatNumber(overview?.currentStreakDays));
    setText("bestStreakDays", formatNumber(overview?.bestStreakDays));

    const progressBar = document.getElementById("challengeProgressBar");
    if (progressBar) {
        progressBar.style.width = `${progressDisplay}%`;
        progressBar.setAttribute("aria-valuenow", String(Math.round(progressDisplay)));
        progressBar.setAttribute(
            "aria-valuetext",
            `${progressRate.toFixed(1)}퍼센트, ${formatNumber(completed)}권 중 ${formatNumber(target)}권`
        );
    }

    if (progressRate > 100 && overTargetCount > 0) {
        setText("challengeAchievementBadge", `목표 초과 달성 +${formatNumber(overTargetCount)}권`);
        setHidden("challengeAchievementBadge", false);
    } else {
        setHidden("challengeAchievementBadge", true);
    }

    setHidden("statsEmptyGuide", hasMeaningfulData);
    const previousMonthly = previousOverview?.monthlyReadings || [];
    const previousCategories = previousOverview?.categoryRatios || [];
    const previousYear = Number(previousOverview?.year || (Number(overview?.year || 0) - 1));
    setText("monthlyCompareHint", `${previousYear}년 대비 월별 완독 증감`);
    setText("categoryCompareHint", `${previousYear}년 대비 카테고리별 완독 증감`);
    renderMonthlyChart(overview?.monthlyReadings || [], previousMonthly);
    renderCategoryChart(overview?.categoryRatios || [], previousCategories);
}

export function renderCalendar(calendarRows, year, month, selectedDay) {
    const label = document.getElementById("calendarMonthLabel");
    const grid = document.getElementById("calendarGrid");
    const summary = document.getElementById("calendarSummary");
    if (!label || !grid || !summary) {
        return;
    }

    label.textContent = `${year}년 ${toMonthLabel(month)}`;

    const rows = Array.isArray(calendarRows) ? calendarRows : [];
    const byDay = new Map(rows.map((row) => [Number(row.day), row]));

    const firstWeekday = new Date(year, month - 1, 1).getDay();
    const daysInMonth = new Date(year, month, 0).getDate();
    let cells = "";

    for (let i = 0; i < firstWeekday; i++) {
        cells += `<div class="calendar-cell is-empty"></div>`;
    }

    for (let day = 1; day <= daysInMonth; day++) {
        const activity = byDay.get(day);
        const sessionCount = Number(activity?.sessionCount || 0);
        const totalPages = Number(activity?.totalPages || 0);
        const totalMinutes = Number(activity?.totalMinutes || 0);
        const className = intensityClass(sessionCount);
        const isSelected = Number(selectedDay) === day;
        const selectedClass = isSelected ? "is-selected" : "";
        const tooltip = sessionCount > 0
            ? `${day}일: ${sessionCount}회 · ${totalPages}p · ${totalMinutes}분`
            : `${day}일: 기록 없음`;

        cells += `
            <div class="calendar-cell">
                <button type="button" class="calendar-day ${className} ${selectedClass}" data-day="${day}" id="calendar-day-${day}" title="${tooltip}" aria-label="${tooltip}" aria-pressed="${isSelected ? "true" : "false"}" tabindex="${isSelected ? "0" : "-1"}">
                    <span class="day-number">${day}</span>
                    <span class="day-meta">${sessionCount > 0 ? `${sessionCount}회` : "-"}</span>
                </button>
            </div>
        `;
    }

    const totalCells = firstWeekday + daysInMonth;
    const trailing = (7 - (totalCells % 7)) % 7;
    for (let i = 0; i < trailing; i++) {
        cells += `<div class="calendar-cell is-empty"></div>`;
    }

    grid.innerHTML = cells;

    const activeDays = rows.length;
    const totalSessions = rows.reduce((sum, row) => sum + Number(row.sessionCount || 0), 0);
    const totalPages = rows.reduce((sum, row) => sum + Number(row.totalPages || 0), 0);
    const totalMinutes = rows.reduce((sum, row) => sum + Number(row.totalMinutes || 0), 0);

    if (activeDays === 0) {
        summary.textContent = `${year}년 ${toMonthLabel(month)}에는 기록된 독서 세션이 없습니다.`;
    } else {
        summary.textContent =
            `활동일 ${formatNumber(activeDays)}일 · 세션 ${formatNumber(totalSessions)}회 · ${formatNumber(totalPages)}p · ${formatNumber(totalMinutes)}분`;
    }
}

export function renderCalendarDetail(calendarRows, year, month, selectedDay) {
    const title = document.getElementById("calendarDetailTitle");
    const hint = document.getElementById("calendarDetailHint");
    const sessions = document.getElementById("calendarDetailSessions");
    const pages = document.getElementById("calendarDetailPages");
    const minutes = document.getElementById("calendarDetailMinutes");
    if (!title || !hint || !sessions || !pages || !minutes) {
        return;
    }

    const rows = Array.isArray(calendarRows) ? calendarRows : [];
    const day = Number(selectedDay);
    if (!Number.isInteger(day) || day < 1) {
        title.textContent = "일자별 상세";
        hint.textContent = "날짜를 선택하면 상세 지표를 보여줍니다.";
        sessions.textContent = "-";
        pages.textContent = "-";
        minutes.textContent = "-";
        return;
    }

    const selected = rows.find((row) => Number(row?.day) === day);
    title.textContent = formatDateTitle(year, month, day);
    if (selected) {
        const sessionCount = Number(selected.sessionCount || 0);
        const totalPages = Number(selected.totalPages || 0);
        const totalMinutes = Number(selected.totalMinutes || 0);
        hint.textContent = sessionCount > 0
            ? `독서 세션 ${formatNumber(sessionCount)}회가 기록되었습니다.`
            : "기록은 있으나 세션 수가 0으로 집계되었습니다.";
        sessions.textContent = formatNumber(sessionCount);
        pages.textContent = `${formatNumber(totalPages)}p`;
        minutes.textContent = `${formatNumber(totalMinutes)}분`;
    } else {
        hint.textContent = "선택한 날짜에는 독서 기록이 없습니다.";
        sessions.textContent = "0";
        pages.textContent = "0p";
        minutes.textContent = "0분";
    }
}

export function renderStatsReady(year, month) {
    setText("statsState", `${year}년 ${toMonthLabel(month)} 기준 통계`);
    setText("yearFlowLabel", `${year}년`);
}

export function renderStatsError(message, hasCachedData = false) {
    setLoadingMode(false);
    setSkeletonTextMode(false);
    if (hasCachedData) {
        setErrorPanel(true, `${message} 마지막으로 불러온 데이터를 표시합니다.`);
        setText("statsState", "일시적인 오류가 발생해 마지막 성공 데이터를 표시 중입니다.");
        return;
    }

    setText("statsState", message);
    setErrorPanel(true, message);
    setText("calendarSummary", "");
    setHidden("challengeAchievementBadge", true);
    setText("calendarDetailTitle", "일자별 상세");
    setText("calendarDetailHint", "");
    setText("calendarDetailSessions", "-");
    setText("calendarDetailPages", "-");
    setText("calendarDetailMinutes", "-");
    setText("monthlyCompareHint", "");
    setText("categoryCompareHint", "");
    setText("monthlyChartA11y", "월별 완독 차트를 불러오지 못했습니다.");
    setText("categoryChartA11y", "카테고리 차트를 불러오지 못했습니다.");
    setAttribute("challengeProgressBar", "aria-valuenow", "0");
    setAttribute("challengeProgressBar", "aria-valuetext", "진행률 정보 없음");

    const monthlyChart = document.getElementById("monthlyChart");
    if (monthlyChart) {
        monthlyChart.innerHTML = "";
    }

    const categoryChart = document.getElementById("categoryChart");
    if (categoryChart) {
        categoryChart.innerHTML = "";
    }

    const calendarGrid = document.getElementById("calendarGrid");
    if (calendarGrid) {
        calendarGrid.innerHTML = "";
    }
}
