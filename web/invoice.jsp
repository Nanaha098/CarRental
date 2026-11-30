<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Hóa đơn thanh toán" />
</jsp:include>

<div class="container page-shell invoice-shell">
    <div class="invoice-paper" id="invoice">
        <div class="invoice-top">
            <div>
                <div class="invoice-brand">
                    <i class="bi bi-car-front-fill me-2"></i>CarRental
                </div>
                <span class="section-kicker">PAYMENT RECEIPT</span>
            </div>
            <div class="invoice-mark">
                <i class="bi bi-receipt-cutoff"></i>
            </div>
        </div>

        <div class="invoice-title">
            <div>
                <h1>Hóa đơn thanh toán</h1>
                <p>Thông tin xác nhận giao dịch trên hệ thống.</p>
            </div>
            <div class="invoice-number">
                MÃ ĐƠN
                <strong>#${payment.rentalId}</strong>
            </div>
        </div>

        <div class="invoice-meta">
            <div>
                <small>Khách hàng</small>
                <b>${payment.customerName}</b>
            </div>
            <div>
                <small>Ngày tạo</small>
                <b>${payment.createdAt}</b>
            </div>
            <div>
                <small>Mã giao dịch</small>
                <b>${payment.transactionCode}</b>
            </div>
        </div>

        <div class="invoice-table-wrap">
            <table class="table invoice-table">
                <thead>
                    <tr>
                        <th>Chi tiết</th>
                        <th class="text-end">Thông tin</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>Xe thuê</td>
                        <td class="text-end fw-semibold">${payment.carName}</td>
                    </tr>
                    <tr>
                        <td>Phương thức thanh toán</td>
                        <td class="text-end">${payment.paymentMethod}</td>
                    </tr>
                    <tr>
                        <td>Trạng thái</td>
                        <td class="text-end">
                            <c:choose>
                                <c:when test="${payment.status == 'success'}">
                                    <span class="status-pill status-success">Đã thanh toán</span>
                                </c:when>
                                <c:when test="${payment.status == 'failed'}">
                                    <span class="status-pill status-failed">Giao dịch thất bại</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-pill status-pending">Chưa thanh toán</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <div class="invoice-total">
            <span>Tổng thanh toán</span>
            <strong><fmt:formatNumber value="${payment.amount}" /> đ</strong>
        </div>

        <div class="invoice-footnote">
            <i class="bi bi-info-circle me-1"></i>
            Hóa đơn được tạo từ hệ thống CarRental cho mục đích quản lý giao dịch. Đây không phải chứng từ thuế.
        </div>
    </div>

    <div class="invoice-actions">
        <button class="btn btn-brand" onclick="window.print()">
            <i class="bi bi-printer me-2"></i>In hóa đơn
        </button>
        <a class="btn btn-outline-brand" href="${pageContext.request.contextPath}/payment-history">
            Quay lại lịch sử
        </a>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
