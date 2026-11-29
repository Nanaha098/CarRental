// Chatbot FAQ đơn giản
const chatbotData = [
    {
        keywords: ["giá", "bao nhiêu", "giá thuê", "price"],
        answer: "Giá thuê xe dao động từ 600.000đ – 1.800.000đ/ngày tùy loại xe. Bạn có thể xem chi tiết từng xe trên trang chủ."
    },
    {
        keywords: ["loại xe", "có xe gì", "dòng xe", "sedan", "suv"],
        answer: "Chúng tôi có Sedan, SUV, Hatchback, MPV và Bán tải. Bạn có thể lọc theo loại xe ở trang danh sách."
    },
    {
        keywords: ["thủ tục", "thuê xe", "cần gì", "giấy tờ"],
        answer: "Bạn chỉ cần đăng nhập → chọn xe → chọn ngày nhận/trả → thanh toán. Khi nhận xe mang theo CMND/CCCD và bằng lái xe hạng B1 trở lên."
    },
    {
        keywords: ["bằng lái", "bằng lái xe", "gplx"],
        answer: "Có. Khi nhận xe bạn cần xuất trình bằng lái xe hạng B1 trở lên còn hạn sử dụng."
    },
    {
        keywords: ["giao xe", "tận nơi", "ship"],
        answer: "Hiện tại chúng tôi hỗ trợ nhận xe tại văn phòng. Một số khu vực nội thành có thể hỗ trợ giao xe, vui lòng liên hệ admin."
    },
    {
        keywords: ["hủy", "hủy đơn", "hủy thuê"],
        answer: "Bạn có thể hủy đơn trước 24 giờ so với ngày nhận xe. Hủy sát giờ có thể bị tính phí."
    },
    {
        keywords: ["thanh toán", "trả tiền", "momo", "vnpay"],
        answer: "Chúng tôi hỗ trợ thanh toán qua MoMo, VNPay hoặc tiền mặt khi nhận xe."
    },
    {
        keywords: ["xin chào", "hello", "hi", "chào"],
        answer: "Xin chào! Tôi là trợ lý ảo của hệ thống Cho thuê ô tô. Bạn cần hỗ trợ gì nào?"
    },
    {
        keywords: ["cảm ơn", "thanks", "thank"],
        answer: "Không có gì ạ! Nếu cần thêm thông tin cứ hỏi tôi nhé."
    }
];

function toggleChatbot() {
    const box = document.getElementById("chatbotBox");
    box.classList.toggle("active");
}

function sendMessage() {
    const input = document.getElementById("chatInput");
    const message = input.value.trim();
    if (!message) return;

    appendMessage(message, "user");
    input.value = "";

    setTimeout(() => {
        const answer = findAnswer(message);
        appendMessage(answer, "bot");
    }, 500);
}

function findAnswer(message) {
    const lower = message.toLowerCase();
    for (let item of chatbotData) {
        for (let keyword of item.keywords) {
            if (lower.includes(keyword)) {
                return item.answer;
            }
        }
    }
    return "Xin lỗi, tôi chưa hiểu câu hỏi của bạn. Bạn có thể hỏi về giá thuê, thủ tục, loại xe, thanh toán...";
}

function appendMessage(text, type) {
    const container = document.getElementById("chatMessages");
    const div = document.createElement("div");
    div.className = "message " + type;
    div.textContent = text;
    container.appendChild(div);
    container.scrollTop = container.scrollHeight;
}

// Cho phép nhấn Enter để gửi
document.addEventListener("DOMContentLoaded", function() {
    const input = document.getElementById("chatInput");
    if (input) {
        input.addEventListener("keypress", function(e) {
            if (e.key === "Enter") {
                sendMessage();
            }
        });
    }
});
