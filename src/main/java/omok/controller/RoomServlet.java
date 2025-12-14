package omok.controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.IOException;

@WebServlet("/room")
public class RoomServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String roomId = req.getParameter("roomId");
        req.setAttribute("roomId", roomId);
        RequestDispatcher rd = req.getRequestDispatcher("/WEB-INF/views/game.jsp");
        rd.forward(req, resp);
    }
}