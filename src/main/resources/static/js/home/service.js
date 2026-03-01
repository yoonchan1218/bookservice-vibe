export async function fetchHomeOverview(keyword = "", latestLimit = 6, popularLimit = 6) {
    const params = new URLSearchParams();
    if (keyword && keyword.trim().length > 0) {
        params.set("keyword", keyword.trim());
    }
    params.set("latestLimit", String(latestLimit));
    params.set("popularLimit", String(popularLimit));

    const response = await fetch(`/api/home/overview?${params.toString()}`, {
        headers: {
            "Accept": "application/json"
        }
    });

    if (!response.ok) {
        throw new Error("홈 데이터를 불러오지 못했습니다.");
    }
    return response.json();
}
