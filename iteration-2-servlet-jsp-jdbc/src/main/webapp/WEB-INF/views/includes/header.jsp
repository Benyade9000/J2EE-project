<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hotline - Support technique</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/static/style.css">
</head>
<body>
<header class="topbar">
    <a class="brand" href="<%= request.getContextPath() %>/support?action=new">Hotline &mdash; Support technique</a>
    <nav>
        <a href="<%= request.getContextPath() %>/support?action=new">Nouvelle demande</a>
        <a href="<%= request.getContextPath() %>/support?action=list">Demandes</a>
    </nav>
</header>
<main class="container">
