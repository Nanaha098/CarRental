<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/admin-header.jsp">
    <jsp:param name="title" value="Quản lý thanh toán" />
    <jsp:param name="active" value="payments" />
</jsp:include>

<h3 class="mb-4">Quản lý thanh toán</h3>

<div class="alert alert-info">
    Admin chỉ xác nhận giao dịch tiền mặt sau khi đã thu tiền thực tế. Giao dịch MoMo/VNPay ở đây là dữ liệu mô phỏng.
</div>

<div class="table-responsive">
    <table class="table table-hover bg-white shadow-sm align-middle">
        <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Mã giao dịch</th>
                <th>Khách hàng</th>
                <th>Đơn</th>
                <th>Xe</th>
                <th>Phương thức</th>
                <th>Số tiền</th>
                <th>Ngày tạo</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="p" items="${payments}">
                <tr>
                    <td>${p.id}</td>
                    <td>${p.transactionCode}</td>
                    <td>${p.customerName}</td>
                    <td>#${p.rentalId}</td>
                    <td>${p.carName}</td>
                    <td>${p.paymentMethod}</td>
                    <td><fmt:formatNumber value="${p.amount}" /> đ</td>
                    <td>${p.createdAt}</td>
                    <td>
                        <c:choose>
                            <c:when test="${p.status == 'success'}">
                                <span class="badge bg-success">Thành công</span>
                            </c:when>
                            <c:when test="${p.status == 'failed'}">
                                <span class="badge bg-danger">Thất bại</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-warning text-dark">Chờ thanh toán</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:if test="${p.status == 'pending' && p.paymentMethod == 'TienMat'}">
                            <form method="post" 
                                  action="${pageContext.request.contextPath}/admin/payments" 
                                  onsubmit="return confirm('Xác nhận đã thu tiền mặt?')">
                                <input type="hidden" name="paymentId" value="${p.id}">
                                <button class="btn btn-sm btn-success">Đã thu tiền</button>
                            </form>
                        </c:if>
                        <a class="btn btn-sm btn-outline-primary mt-1" 
                           href="${pageContext.request.contextPath}/invoice?id=${p.rentalId}">
                            Hóa đơn
                        </a>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="includes/admin-footer.jsp" />