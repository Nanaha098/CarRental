<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${param.title} - Admin CarRental</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body class="admin-body">
<nav class="navbar navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard">
            <i class="bi bi-speedometer2"></i> Admin CarRental
        </a>
        <div class="d-flex align-items-center text-white">
            <span class="me-3">${sessionScope.user.fullname}</span>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light btn-sm me-2">Về trang chủ</a>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm">Đăng xuất</a>
        </div>
    </div>
</nav>

<div class="container-fluid">
    <div class="row">
        <div class="col-md-2 admin-sidebar p-0">
            <nav class="nav flex-column py-3">
                <a class="nav-link ${param.active == 'dashboard' ? 'active' : ''}" 
                   href="${pageContext.request.contextPath}/admin/dashboard">
                    <i class="bi bi-speedometer2"></i> Dashboard
                </a>
                <a class="nav-link ${param.active == 'cars' ? 'active' : ''}" 
                   href="${pageContext.request.contextPath}/admin/cars">
                    <i class="bi bi-car-front"></i> Quản lý xe
                </a>
                <a class="nav-link ${param.active == 'rentals' ? 'active' : ''}" 
                   href="${pageContext.request.contextPath}/admin/rentals">
                    <i class="bi bi-journal-text"></i> Đơn thuê
                </a>
                <a class="nav-link ${param.active == 'payments' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/payments">
                    <i class="bi bi-credit-card"></i> Thanh toán
                </a>
                <a class="nav-link ${param.active == 'users' ? 'active' : ''}" 
                   href="${pageContext.request.contextPath}/admin/users">
                    <i class="bi bi-people"></i> Người dùng
                </a>
            </nav>
        </div>
        <div class="col-md-10 p-4">
