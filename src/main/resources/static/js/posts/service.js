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

export async function fetchPostPage({keyword = "", type = "all", tag = "all", year = "all", page = 1, size = 10, sort = "latest"} = {}) {
    const queryString = toQuery({keyword, type, tag, year, page, size, sort});
    const response = await fetch(`/api/posts?${queryString}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("리뷰 목록 데이터를 불러오지 못했습니다.");
    }
    return response.json();
}

export async function fetchPostDetail(slug) {
    const response = await fetch(`/api/posts/${encodeURIComponent(slug)}`, {
        headers: {
            "Accept": "application/json"
        }
    });
    if (!response.ok) {
        throw new Error("리뷰 상세 데이터를 불러오지 못했습니다.");
    }
    return response.json();
}

export async function createComment({postId, writerName, content}) {
    const response = await fetch("/api/comments", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json"
        },
        body: JSON.stringify({postId, writerName, content})
    });
    if (!response.ok) {
        throw new Error("댓글 등록에 실패했습니다.");
    }
    return response.json();
}
