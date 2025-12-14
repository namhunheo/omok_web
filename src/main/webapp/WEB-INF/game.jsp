<%@ page contentType="text/html; charset=UTF-8" %>
<html>
<head>
  <title>Omok</title>
  <link rel="stylesheet" href="<%=request.getContextPath()%>/static/css/app.css">
</head>
<body>
  <h2>Room: ${roomId}</h2>
  <canvas id="board" width="600" height="600"></canvas>

  <script>
    window.__ROOM_ID__ = "<%= request.getAttribute("roomId") %>";
  </script>
  <script src="<%=request.getContextPath()%>/static/js/game.js"></script>
</body>
</html>
