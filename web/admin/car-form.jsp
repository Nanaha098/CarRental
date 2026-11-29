<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="includes/admin-header.jsp">
    <jsp:param name="title" value="${car != null ? 'Sửa xe' : 'Thêm xe'}"/>
    <jsp:param name="active" value="cars"/>
</jsp:include>

<h3 class="mb-4">${car != null ? 'Sửa thông tin xe' : 'Thêm xe mới'}</h3>

<div class="card shadow-sm">
    <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/admin/cars">
            <c:if test="${car != null}">
                <input type="hidden" name="id" value="${car.id}">
            </c:if>
            
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Tên xe *</label>
                    <input type="text" name="name" class="form-control" required
                           value="${car != null ? car.name : ''}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Hãng xe</label>
                    <input type="text" name="brand" class="form-control"
                           value="${car != null ? car.brand : ''}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Loại xe</label>
                    <select name="type" class="form-select">
                        <option value="Sedan" ${car != null && car.type == 'Sedan' ? 'selected' : ''}>Sedan</option>
                        <option value="SUV" ${car != null && car.type == 'SUV' ? 'selected' : ''}>SUV</option>
                        <option value="Hatchback" ${car != null && car.type == 'Hatchback' ? 'selected' : ''}>Hatchback</option>
                        <option value="MPV" ${car != null && car.type == 'MPV' ? 'selected' : ''}>MPV</option>
                        <option value="Bán tải" ${car != null && car.type == 'Bán tải' ? 'selected' : ''}>Bán tải</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Số chỗ</label>
                    <input type="number" name="seats" class="form-control" min="2" max="16"
                           value="${car != null ? car.seats : 5}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">Giá thuê / ngày (VNĐ) *</label>
                    <input type="number" name="pricePerDay" class="form-control" required min="0"
                           value="${car != null ? car.pricePerDay : ''}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Tên file ảnh (ví dụ: vios.jpg)</label>
                    <input type="text" name="image" class="form-control"
                           value="${car != null ? car.image : 'default-car.jpg'}">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Trạng thái</label>
                    <select name="status" class="form-select">
                        <option value="available" ${car != null && car.status == 'available' ? 'selected' : ''}>Còn xe</option>
                        <option value="rented" ${car != null && car.status == 'rented' ? 'selected' : ''}>Đang thuê</option>
                        <option value="maintenance" ${car != null && car.status == 'maintenance' ? 'selected' : ''}>Bảo trì</option>
                        <option value="hidden" ${car != null && car.status == 'hidden' ? 'selected' : ''}>Ẩn</option>
                    </select>
                </div>
                <div class="col-12">
                    <label class="form-label">Mô tả</label>
                    <textarea name="description" class="form-control" rows="3">${car != null ? car.description : ''}</textarea>
                </div>
            </div>
            
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">
                    ${car != null ? 'Cập nhật' : 'Thêm xe'}
                </button>
                <a href="${pageContext.request.contextPath}/admin/cars" class="btn btn-outline-secondary">Hủy</a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="includes/admin-footer.jsp"/>
