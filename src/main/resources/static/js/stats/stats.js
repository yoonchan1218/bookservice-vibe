import {fetchStatsCalendar, fetchStatsOverview} from "./service.js";
import {bindCalendarDaySelect, bindCalendarNavigation, bindStatsFilter, bindStatsRetry, bindYearFlow} from "./event.js";
import {
    renderCalendar,
    renderCalendarDetail,
    renderStatsError,
    renderStatsLoading,
    renderStatsOverview,
    renderStatsReady
} from "./layout.js";

function normalizeYear(value) {
    const parsed = Number(value);
    const currentYear = new Date().getFullYear();
    if (!Number.isInteger(parsed) || parsed < 2000 || parsed > 2100) {
        return currentYear;
    }
    return parsed;
}

function normalizeMonth(value) {
    const parsed = Number(value);
    const currentMonth = new Date().getMonth() + 1;
    if (!Number.isInteger(parsed) || parsed < 1 || parsed > 12) {
        return currentMonth;
    }
    return parsed;
}

function initialState() {
    const root = document.getElementById("statsPage");
    return {
        year: normalizeYear(root?.dataset.year),
        month: normalizeMonth(root?.dataset.month),
        selectedDay: null,
        calendarRows: [],
        hasLoadedOnce: false,
        isLoading: false
    };
}

function syncForm(state) {
    const form = document.getElementById("statsFilterForm");
    if (!form) {
        return;
    }
    form.year.value = String(state.year);
    form.month.value = String(state.month);
}

function syncUrl(state) {
    const query = new URLSearchParams();
    query.set("year", String(state.year));
    query.set("month", String(state.month));
    history.replaceState(null, "", `/stats?${query.toString()}`);
}

function moveMonth(state, shift) {
    let nextYear = state.year;
    let nextMonth = state.month + shift;
    if (nextMonth <= 0) {
        nextMonth = 12;
        nextYear -= 1;
    } else if (nextMonth > 12) {
        nextMonth = 1;
        nextYear += 1;
    }
    state.year = normalizeYear(nextYear);
    state.month = normalizeMonth(nextMonth);
}

function moveYear(state, shift) {
    state.year = normalizeYear(state.year + shift);
}

function normalizeSelectedDay(state) {
    const daysInMonth = new Date(state.year, state.month, 0).getDate();
    if (!Number.isInteger(state.selectedDay) || state.selectedDay < 1 || state.selectedDay > daysInMonth) {
        state.selectedDay = null;
    }

    if (state.selectedDay == null) {
        const firstActiveDay = state.calendarRows.find((row) => Number.isInteger(Number(row?.day)) && Number(row.day) > 0);
        state.selectedDay = firstActiveDay ? Number(firstActiveDay.day) : 1;
    }
}

async function loadStats(state) {
    if (state.isLoading) {
        return;
    }
    state.isLoading = true;
    renderStatsLoading();
    try {
        const previousYear = Math.max(2000, state.year - 1);
        const [overview, previousOverview, calendarRows] = await Promise.all([
            fetchStatsOverview(state.year),
            fetchStatsOverview(previousYear),
            fetchStatsCalendar(state.year, state.month)
        ]);
        state.year = normalizeYear(overview?.year ?? state.year);
        state.calendarRows = Array.isArray(calendarRows) ? calendarRows : [];
        normalizeSelectedDay(state);
        renderStatsOverview(overview, previousOverview);
        renderCalendar(state.calendarRows, state.year, state.month, state.selectedDay);
        renderCalendarDetail(state.calendarRows, state.year, state.month, state.selectedDay);
        renderStatsReady(state.year, state.month);
        syncForm(state);
        syncUrl(state);
        state.hasLoadedOnce = true;
    } catch (error) {
        renderStatsError("통계 정보를 불러오지 못했습니다.", state.hasLoadedOnce);
    } finally {
        state.isLoading = false;
    }
}

document.addEventListener("DOMContentLoaded", async () => {
    const state = initialState();
    syncForm(state);

    bindStatsFilter(
        async ({year, month}) => {
            state.year = normalizeYear(year);
            state.month = normalizeMonth(month);
            state.selectedDay = null;
            await loadStats(state);
        },
        async () => {
            const now = new Date();
            state.year = now.getFullYear();
            state.month = now.getMonth() + 1;
            state.selectedDay = null;
            await loadStats(state);
        }
    );

    bindYearFlow(
        async (shift) => {
            moveYear(state, shift);
            state.selectedDay = null;
            await loadStats(state);
        },
        async () => {
            state.year = new Date().getFullYear();
            state.selectedDay = null;
            await loadStats(state);
        }
    );

    bindCalendarNavigation(async (shift) => {
        moveMonth(state, shift);
        state.selectedDay = null;
        await loadStats(state);
    });

    bindCalendarDaySelect((day) => {
        state.selectedDay = day;
        renderCalendar(state.calendarRows, state.year, state.month, state.selectedDay);
        renderCalendarDetail(state.calendarRows, state.year, state.month, state.selectedDay);
    });

    bindStatsRetry(async () => {
        await loadStats(state);
    });

    await loadStats(state);
});
