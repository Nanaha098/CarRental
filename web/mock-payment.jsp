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
                Đây chỉ là giao dịch giả lập. Không nhập số thẻ, OTP hoặc mật khẩu thật.
            </div>

            <form method="post" action="${pageContext.request.contextPath}/mock-payment">
                <input type="hidden" name="paymentId" value="${payment.id}">
                <button class="btn btn-success btn-lg w-100 mb-2" name="result" value="success">
                    <i class="bi bi-check-circle me-2"></i>Giả lập thanh toán thành công
                </button>
                <button class="btn btn-outline-danger w-100" name="result" value="failed">
                    <i class="bi bi-x-circle me-2"></i>Giả lập thanh toán thất bại
                </button>
            </form>

            <a class="gateway-back" href="${pageContext.request.contextPath}/payment-history">
                Để thanh toán sau · Quay lại lịch sử
            </a>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
