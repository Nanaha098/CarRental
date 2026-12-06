
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt"
    uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Giỏ hàng"/>
</jsp:include>

<div class="container page-shell">

    <div class="page-heading">
        <span class="section-kicker">YOUR SELECTION</span>
        <h1>Giỏ hàng của bạn</h1>
        <p>Danh sách xe bạn đang lựa chọn.</p>
    </div>

    <c:choose>

        <c:when test="${empty cartItems}">
            <div class="content-card text-center p-5">
                <i class="bi bi-cart-x display-3"></i>
                <h4>Giỏ hàng đang trống</h4>
                <a href="${pageContext.request.contextPath}/home"
                   class="btn btn-brand mt-3">
                    Khám phá xe ngay
                </a>
            </div>
        </c:when>

        <c:otherwise>

            <c:forEach var="item" items="${cartItems}">

                <div class="content-card mb-3 p-3">

                    <div class="row align-items-center g-3">

                        <div class="col-md-3">
                            <img
                                src="${pageContext.request.contextPath}/images/cars/${item.car.image}"
                                class="img-fluid rounded"
                                alt="${item.car.name}">
                        </div>

                        <div class="col-md-6">

                            <h5>${item.car.name}</h5>

                            <p>${item.car.brand}</p>

                            <p>
                                Ngày nhận: ${item.startDate}
                            </p>

                            <p>
                                Ngày trả: ${item.endDate}
                            </p>

                            <strong>
                                <fmt:formatNumber
                                    value="${item.car.pricePerDay}"/>đ/ngày
                            </strong>

                        </div>

                        <div class="col-md-3">

                            <a href="${pageContext.request.contextPath}/cart?action=remove&id=${item.id}"
                               class="btn btn-outline-danger w-100 mb-2">
                                Xóa khỏi giỏ
                            </a>

                        </div>

                    </div>

                </div>

            </c:forEach>

        </c:otherwise>

    </c:choose>

</div>

<jsp:include page="includes/footer.jsp"/>
