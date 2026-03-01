function toQuery(params) {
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

export async function fetchTagSuggestions({keyword = "", limit = 8} = {}) {
    const query = toQuery({keyword, limit});
    const response = await fetch(`/api/tags?${query}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("태그 추천을 불러오지 못했습니다.");
    }
    return response.json();
}
