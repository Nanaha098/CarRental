<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<footer class="modern-footer">
    <div class="footer-container">
        <!-- Cột 1: Giới thiệu thương hiệu -->
        <div class="footer-col brand-col">
            <h3 class="footer-logo">🚗 Car<span>Rental</span></h3>
            <p class="footer-desc">
                Hệ thống cho thuê xe tự lái và có tài xế uy tín hàng đầu. Thủ tục nhanh gọn, giao xe tận nơi 24/7, cam kết xe đời mới chất lượng cao.
            </p>
            <div class="social-links">
                <a href="#" title="Facebook" aria-label="Facebook">FB</a>
                <a href="#" title="Zalo" aria-label="Zalo">Zalo</a>
                <a href="#" title="YouTube" aria-label="YouTube">YT</a>
                <a href="#" title="TikTok" aria-label="TikTok">TT</a>
            </div>
        </div>

        <!-- Cột 2: Liên kết nhanh -->
        <div class="footer-col">
            <h4>Khám Phá</h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
                <li><a href="${pageContext.request.contextPath}/home#cars-list">Danh sách 25+ dòng xe</a></li>
                <li><a href="${pageContext.request.contextPath}/my-rentals">Lịch sử thuê xe</a></li>
                <li><a href="${pageContext.request.contextPath}/payment-history">Tra cứu thanh toán</a></li>
            </ul>
        </div>

        <!-- Cột 3: Chính sách & Hỗ trợ -->
        <div class="footer-col">
            <h4>Hỗ Trợ Khách Hàng</h4>
            <ul>
                <li><a href="#">Thủ tục thuê xe tự lái</a></li>
                <li><a href="#">Chính sách bảo hiểm & sự cố</a></li>
                <li><a href="#">Bảng giá giao xe tận nơi</a></li>
                <li><a href="#">Câu hỏi thường gặp (FAQ)</a></li>
            </ul>
        </div>

        <!-- Cột 4: Thông tin liên hệ -->
        <div class="footer-col contact-col">
            <h4>Liên Hệ 24/7</h4>
            <ul class="contact-info">
                <li>📍 <strong>Trụ sở:</strong> Đà Lạt, Lâm Đồng, Việt Nam</li>
                <li>📞 <strong>Hotline:</strong> <a href="tel:0901234567">0901 234 567</a></li>
                <li>✉️ <strong>Email:</strong> support@carrental.com</li>
                <li>🕒 <strong>Giờ làm việc:</strong> 06:00 – 23:00 (Cả lễ & CN)</li>
            </ul>
        </div>
    </div>

    <div class="footer-bottom">
        <div class="footer-bottom-container">
            <p>&copy; 2026 <strong>CarRental System</strong>. All rights reserved.</p>
            <div class="payment-badges">
                <span>Thanh toán hỗ trợ:</span>
                <span class="badge">MoMo</span>
                <span class="badge">VNPay</span>
                <span class="badge">Tiền mặt</span>
            </div>
        </div>
    </div>
</footer>

<!-- KHÔI PHỤC CHATBOT -->
<button type="button" class="chatbot-toggle" onclick="toggleChatbot()" title="Trợ lý ảo hỗ trợ">
    <i class="bi bi-chat-dots-fill"></i>
</button>

<div class="chatbot-box" id="chatbotBox">
    <div class="chatbot-header">
        <span><i class="bi bi-robot me-2"></i>Trợ lý ảo CarRental</span>
        <button type="button" onclick="toggleChatbot()" aria-label="Đóng">&times;</button>
    </div>
    <div class="chatbot-messages" id="chatMessages">
        <div class="message bot">Xin chào! Tôi là trợ lý ảo của hệ thống Cho thuê ô tô. Bạn cần hỗ trợ gì về giá thuê, thủ tục hay loại xe nào?</div>
    </div>
    <div class="chatbot-input">
        <input type="text" id="chatInput" placeholder="Nhập câu hỏi của bạn...">
        <button type="button" onclick="sendMessage()"><i class="bi bi-send-fill"></i></button>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/chatbot.js"></script>
</body>
</html>