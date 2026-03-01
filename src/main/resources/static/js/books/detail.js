import {fetchBookDetail, saveBookJournal} from "./service.js";
import {bindJournalSubmit, bindReadingModeToggle} from "./event.js";
import {renderBookDetail, renderDetailError, renderDetailLoading} from "./layout.js";

function getBookId() {
    const root = document.getElementById("bookDetailPage");
    const id = Number(root?.dataset.bookId || "0");
    return Number.isInteger(id) && id > 0 ? id : 0;
}

function canEditJournal() {
    const root = document.getElementById("bookDetailPage");
    return root?.dataset.canEditJournal === "true";
}

document.addEventListener("DOMContentLoaded", async () => {
    const bookId = getBookId();
    if (bookId === 0) {
        renderDetailError("도서 식별자가 없습니다.");
        return;
    }

    const loadDetail = async () => {
        renderDetailLoading();
        const response = await fetchBookDetail(bookId);
        renderBookDetail(response);
    };

    bindReadingModeToggle(() => {});
    if (canEditJournal()) {
        bindJournalSubmit(async (payload) => {
            try {
                await saveBookJournal(bookId, payload);
                await loadDetail();
                alert("저널이 저장되었습니다.");
            } catch (error) {
                alert("저널 저장에 실패했습니다.");
            }
        });
    }

    try {
        await loadDetail();
    } catch (error) {
        renderDetailError("도서 상세 정보를 불러오지 못했습니다.");
    }
});
