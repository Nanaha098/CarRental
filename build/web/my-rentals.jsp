<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Đơn thuê của tôi" />
</jsp:include>

<div class="container page-shell">
    <div class="page-heading heading-row">
        <div>
            <span class="section-kicker">HÀNH TRÌNH CỦA BẠN</span>
            <h1>Đơn thuê của tôi</h1>
            <p>Quản lý các chuyến đi và theo dõi trạng thái đơn thuê.</p>
        </div>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-brand">
            <i class="bi bi-plus-lg me-2"></i>Thuê xe mới
        </a>
    </div>

    <div class="content-card">
        <c:choose>
            <c:when test="${empty rentals}">
                <div class="empty-state">
                    <i class="bi bi-car-front"></i>
                    <h5>Bạn chưa có đơn thuê nào</h5>
                    <p>Khám phá bộ sưu tập xe và bắt đầu hành trình đầu tiên.</p>
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-brand">Tìm xe ngay</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table modern-table align-middle">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Xe</th>
                                <th>Ngày nhận</th>
                                <th>Ngày trả</th>
                                <th>Tổng tiền</th>
                                <th>Thanh toán</th>
                                <th>Trạng thái đơn thuê</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${rentals}" varStatus="loop">
                                <tr>
                                    <td>${loop.index + 1}</td>
                                    <td><b>${r.carName}</b></td>
                                    <td>${r.startDate}</td>
                                    <td>${r.endDate}</td>
                                    <td class="amount-cell">
                                        <fmt:formatNumber value="${r.totalPrice}" type="number" />đ
                                    </td>
                                    <td>${r.paymentMethod}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${r.status == 'paid'}">
                                                <span class="status-pill status-success">Đã thanh toán</span>
                                            </c:when>
                                            <c:when test="${r.status == 'pending'}">
                                                <span class="status-pill status-pending">Chờ thanh toán</span>
                                            </c:when>
                                            <c:when test="${r.status == 'confirmed'}">
                                                <span class="status-pill status-info">Đã xác nhận</span>
                                            </c:when>
                                            <c:when test="${r.status == 'completed'}">
                                                <span class="status-pill status-complete">Hoàn thành</span>
                                            </c:when>
                                            <c:when test="${r.status == 'cancelled'}">
                                                <span class="status-pill status-failed">Đã hủy</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status-pill status-failed">${r.status}</span>
                                            </c:otherwise>
                                        </c:choose>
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
