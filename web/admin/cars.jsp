<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<jsp:include page="includes/admin-header.jsp">
    <jsp:param name="title" value="Quản lý xe"/>
    <jsp:param name="active" value="cars"/>
</jsp:include>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h3 class="mb-0">Quản lý xe</h3>
    <a href="${pageContext.request.contextPath}/admin/cars?action=add" class="btn btn-primary">
        <i class="bi bi-plus-lg"></i> Thêm xe mới
    </a>
</div>

<div class="table-responsive">
    <table class="table table-hover bg-white shadow-sm">
        <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Ảnh</th>
                <th>Tên xe</th>
                <th>Hãng</th>
                <th>Loại</th>
                <th>Chỗ</th>
                <th>Giá/ngày</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="car" items="${cars}">
                <tr>
                    <td>${car.id}</td>
                    <td>
                        <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
                        <c:choose>
                            <c:when test="${fn:startsWith(carFile, 'http')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                            <c:when test="${fn:startsWith(carFile, '/')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                            <c:otherwise><c:set var="carSrc" value="${pageContext.request.contextPath}/images/cars/${carFile}"/></c:otherwise>
                        </c:choose>
                        <img src="${carSrc}" class="admin-car-thumb" alt="${car.name}" loading="lazy"
                             onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg';">
                    </td>
                    <td>${car.name}</td>
                    <td>${car.brand}</td>
                    <td>${car.type}</td>
                    <td>${car.seats}</td>
                    <td><fmt:formatNumber value="${car.pricePerDay}" type="number"/>đ</td>
                    <td>
                        <c:choose>
                            <c:when test="${car.status == 'available'}">
                                <span class="badge bg-success">Còn xe</span>
                            </c:when>
                            <c:when test="${car.status == 'rented'}">
                                <span class="badge bg-warning text-dark">Đang thuê</span>
                            </c:when>
                            <c:when test="${car.status == 'maintenance'}">
                                <span class="badge bg-danger">Bảo trì</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-secondary">${car.status}</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <a href="${pageContext.request.contextPath}/admin/cars?action=edit&id=${car.id}" 
                           class="btn btn-sm btn-outline-primary">Sửa</a>
                        <a href="${pageContext.request.contextPath}/admin/cars?action=delete&id=${car.id}" 
                           class="btn btn-sm btn-outline-danger"
                           onclick="return confirm('Bạn chắc chắn muốn xóa xe này?')">Xóa</a>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="includes/admin-footer.jsp"/>
