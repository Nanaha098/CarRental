<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Lịch sử thanh toán" />
</jsp:include>

<div class="container page-shell">
    <div class="page-heading heading-row">
        <div>
            <span class="section-kicker">QUẢN LÝ GIAO DỊCH</span>
            <h1>Lịch sử thanh toán</h1>
            <p>Theo dõi trạng thái và xem lại hóa đơn của bạn.</p>
        </div>
        <a class="btn btn-outline-brand" href="${pageContext.request.contextPath}/my-rentals">
            <i class="bi bi-journal-text me-2"></i>Đơn thuê của tôi
        </a>
    </div>

    <div class="content-card">
        <c:choose>
            <c:when test="${empty payments}">
                <div class="empty-state">
                    <i class="bi bi-receipt"></i>
                    <h5>Chưa có giao dịch nào</h5>
                    <p>Các giao dịch của bạn sẽ xuất hiện tại đây sau khi tạo đơn thuê.</p>
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-brand">Khám phá xe</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table modern-table align-middle">
                        <thead>
                            <tr>
                                <th>Mã giao dịch</th>
                                <th>Đơn thuê / Xe</th>
                                <th>Phương thức</th>
                                <th>Số tiền</th>
                                <th>Thời gian</th>
                                <th>TT Thanh toán</th>
                                <th>TT Đơn thuê</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${payments}">
                                <tr>
                                    <td>
                                        <span class="transaction-code">${p.transactionCode}</span>
                                    </td>
                                    <td>
                                        <b>#${p.rentalId}</b>
                                        <small class="d-block text-muted">${p.carName}</small>
                                    </td>
                                    <td>${p.paymentMethod}</td>
                                    <td class="amount-cell">
                                        <fmt:formatNumber value="${p.amount}" /> đ
                                    </td>
                                    <td>${p.createdAt}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${p.status == 'success'}">
                                                <span class="status-pill status-success">Thành công</span>
                                            </c:when>
                                            <c:when test="${p.status == 'failed'}">
                                                <span class="status-pill status-failed">Thất bại</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status-pill status-pending">Chờ thanh toán</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${p.rentalStatus == 'paid'}">
                                                <span class="status-pill status-success">Đã thanh toán</span>
                                            </c:when>
                                            <c:when test="${p.rentalStatus == 'pending'}">
                                                <span class="status-pill status-pending">Chờ thanh toán</span>
                                            </c:when>
                                            <c:when test="${p.rentalStatus == 'confirmed'}">
                                                <span class="status-pill status-info">Đã xác nhận</span>
                                            </c:when>
                                            <c:when test="${p.rentalStatus == 'completed'}">
                                                <span class="status-pill status-complete">Hoàn thành</span>
                                            </c:when>
                                            <c:when test="${p.rentalStatus == 'cancelled'}">
                                                <span class="status-pill status-failed">Đã hủy</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status-pill status-failed">${p.rentalStatus}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-nowrap">
                                        <a class="btn btn-sm btn-outline-brand" href="${pageContext.request.contextPath}/invoice?id=${p.rentalId}">
                                            Hóa đơn
                                        </a>
                                        <c:if test="${p.status == 'pending' && p.paymentMethod != 'TienMat'}">
                                            <a class="btn btn-sm btn-brand ms-1" href="${pageContext.request.contextPath}/mock-payment?rentalId=${p.rentalId}">
                                                Thanh toán
                                            </a>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
