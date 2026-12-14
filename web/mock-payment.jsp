<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Thanh toán mô phỏng" />
</jsp:include>

<div class="container page-shell">
    <div class="mock-gateway">
        <div class="gateway-top">
            <span class="gateway-brand">
                <i class="bi bi-shield-lock-fill me-2"></i>CARRENTAL PAY
            </span>
            <span class="gateway-demo">DEMO GATEWAY</span>
        </div>

        <div class="gateway-content">
            <div class="gateway-symbol">
                <c:choose>
                    <c:when test="${payment.paymentMethod == 'MoMo'}">M</c:when>
                    <c:otherwise>V</c:otherwise>
                </c:choose>
            </div>

            <span class="section-kicker">CỔNG THANH TOÁN MÔ PHỎNG</span>
            <h1>${payment.paymentMethod}</h1>
            <p class="text-muted">Xác nhận kết quả giao dịch thử nghiệm của bạn.</p>

            <div class="gateway-amount">
                <small>Số tiền cần thanh toán</small>
                <strong><fmt:formatNumber value="${payment.amount}" /> đ</strong>
            </div>

            <div class="gateway-details">
                <div>
                    <span>Mã giao dịch</span>
                    <b>${payment.transactionCode}</b>
                </div>
                <div>
                    <span>Mã đơn thuê</span>
                    <b>#${payment.rentalId}</b>
                </div>
                <div>
                    <span>Nội dung</span>
                    <b>${payment.carName}</b>
                </div>
            </div>

            <div class="alert alert-warning text-start small">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                Đây là ví thanh toán giả lập dành cho đồ án. Chỉ sử dụng tài khoản demo bên dưới,
                không nhập thông tin ngân hàng, mật khẩu hoặc OTP thật.
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger text-start" role="alert">${error}</div>
            </c:if>

            <div class="alert alert-info text-start small">
                <b>Tài khoản demo để thử:</b><br>
                Số điện thoại: <code>0900000001</code> · PIN: <code>123456</code><br>
                Tài khoản dự phòng: <code>0900000002</code> · PIN: <code>654321</code>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/mock-payment">
                <input type="hidden" name="paymentId" value="${payment.id}">
                <div class="mb-3 text-start">
                    <label for="phone" class="form-label fw-semibold">Tài khoản ví (số điện thoại)</label>
                    <input class="form-control form-control-lg" type="tel" id="phone" name="phone"
                           inputmode="numeric" autocomplete="off" maxlength="20"
                           placeholder="Nhập số điện thoại demo" required>
                </div>
                <div class="mb-3 text-start">
                    <label for="pin" class="form-label fw-semibold">Mã PIN</label>
                    <input class="form-control form-control-lg" type="password" id="pin" name="pin"
                           inputmode="numeric" autocomplete="off" minlength="6" maxlength="6"
                           placeholder="Nhập PIN 6 chữ số" required>
                </div>
                <button class="btn btn-success btn-lg w-100" type="submit">
                    <i class="bi bi-lock-fill me-2"></i>Xác nhận thanh toán
                </button>
            </form>
            <a class="gateway-back" href="${pageContext.request.contextPath}/payment-history">
                Để thanh toán sau · Quay lại lịch sử
            </a>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
