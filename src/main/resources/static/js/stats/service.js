function buildQuery(params) {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([key, value]) => {
        if (value == null) {
            return;
        }
        const text = String(value).trim();
        if (text.length === 0) {
            return;
        }
        query.set(key, text);
    });
    return query.toString();
}

export async function fetchStatsOverview(year) {
    const query = buildQuery({year});
    const response = await fetch(`/api/stats?${query}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("통계 개요를 불러오지 못했습니다.");
    }
    return response.json();
}

export async function fetchStatsCalendar(year, month) {
    const query = buildQuery({year, month});
    const response = await fetch(`/api/stats/calendar?${query}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("달력 통계를 불러오지 못했습니다.");
    }
    return response.json();
}
