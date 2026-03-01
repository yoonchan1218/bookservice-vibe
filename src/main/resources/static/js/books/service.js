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

export async function fetchBookPage({keyword = "", category = "all", status = "all", tag = "all", year = "all", sort = "recent", page = 1, size = 12} = {}) {
    const query = buildQuery({keyword, category, status, tag, year, sort, page, size});
    const response = await fetch(`/api/books?${query}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("서재 데이터를 불러오지 못했습니다.");
    }
    return response.json();
}

export async function fetchBookDetail(bookId) {
    const response = await fetch(`/api/books/${bookId}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("도서 상세를 불러오지 못했습니다.");
    }
    return response.json();
}

export async function saveBookJournal(bookId, payload) {
    const response = await fetch(`/api/books/${bookId}/journal`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json"
        },
        body: JSON.stringify(payload)
    });
    if (!response.ok) {
        throw new Error("저널 저장에 실패했습니다.");
    }
    return response.json();
}
