package com.example;

import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

public class NotificationServlet extends HttpServlet {
    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        StringBuilder json = new StringBuilder("[");
        synchronized (messages) {
            for (int i = 0; i < messages.size(); i++) {
                json.append("\"").append(messages.get(i).replace("\"", "\\\"")).append("\"");
                if (i < messages.size() - 1) json.append(",");
            }
        }
        json.append("]");
        out.write(json.toString());
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        BufferedReader reader = req.getReader();
        resp.setHeader("Access-Control-Allow-Origin", "*");
        String message = reader.readLine();
        if (message != null && !message.isEmpty()) {
            messages.add(message);
            resp.getWriter().write("Message added: " + message);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Empty message");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        String idParam = req.getParameter("id");
        BufferedReader reader = req.getReader();
        String newMsg = reader.readLine();

        if (idParam == null || newMsg == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Missing id or message");
            return;
        }

        int id = Integer.parseInt(idParam);
        if (id >= 0 && id < messages.size()) {
            messages.set(id, newMsg);
            resp.getWriter().write("Message updated!");
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("Message not found");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        String idParam = req.getParameter("id");
        if ("/all".equals(req.getPathInfo())) {
            messages.clear();
            resp.getWriter().write("All messages cleared");
            return;
        }
        if (idParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Missing id");
            return;
        }

        int id = Integer.parseInt(idParam);
        if (id >= 0 && id < messages.size()) {
            messages.remove(id);
            resp.getWriter().write("Message deleted");
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("Message not found");
        }
    }
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

}

