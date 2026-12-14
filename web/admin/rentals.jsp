<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/admin-header.jsp">
    <jsp:param name="title" value="Quản lý đơn thuê"/>
    <jsp:param name="active" value="rentals"/>
</jsp:include>

<h3 class="mb-4">Quản lý đơn thuê</h3>

<div class="table-responsive">
    <table class="table table-hover bg-white shadow-sm">
        <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Khách hàng</th>
                <th>Xe</th>
                <th>Ngày nhận</th>
                <th>Ngày trả</th>
                <th>Tổng tiền</th>
                <th>Thanh toán</th>
                <th>Trạng thái đơn thuê</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="r" items="${rentals}">
                <tr>
                    <td>${r.id}</td>
                    <td>${r.userFullname}</td>
                    <td>${r.carName}</td>
                    <td>${r.startDate}</td>
                    <td>${r.endDate}</td>
                    <td><fmt:formatNumber value="${r.totalPrice}" type="number"/>đ</td>
                    <td>${r.paymentMethod}</td>
                    <td>
                        <c:choose>
                            <c:when test="${r.status == 'paid'}">
                                <span class="badge bg-success">Đã thanh toán</span>
                            </c:when>
                            <c:when test="${r.status == 'pending'}">
                                <span class="badge bg-warning text-dark">Chờ xác nhận</span>
                            </c:when>
                            <c:when test="${r.status == 'confirmed'}">
                                <span class="badge bg-info">Đã xác nhận</span>
                            </c:when>
                            <c:when test="${r.status == 'completed'}">
                                <span class="badge bg-primary">Hoàn thành</span>
                            </c:when>
                            <c:when test="${r.status == 'cancelled'}">
                                <span class="badge bg-danger">Đã hủy</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-secondary">${r.status}</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div class="dropdown">
                            <button class="btn btn-sm btn-outline-secondary dropdown-toggle" data-bs-toggle="dropdown">
                                Cập nhật
                            </button>
                            <ul class="dropdown-menu">
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/admin/rentals?action=updateStatus&id=${r.id}&status=confirmed">Xác nhận</a></li>
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/admin/rentals?action=updateStatus&id=${r.id}&status=completed">Hoàn thành</a></li>
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/admin/rentals?action=updateStatus&id=${r.id}&status=cancelled">Hủy đơn</a></li>
                            </ul>
                        </div>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="includes/admin-footer.jsp"/>
