package com.syncspace.websocket;

import com.syncspace.mapper.RoomMapper;
import com.syncspace.security.JwtUtil;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;
    private final RoomMapper roomMapper;

    public WebSocketAuthInterceptor(JwtUtil jwtUtil, RoomMapper roomMapper) {
        this.jwtUtil = jwtUtil;
        this.roomMapper = roomMapper;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (request instanceof ServletServerHttpRequest servletRequest) {
            String token = servletRequest.getServletRequest().getParameter("token");
            if (token != null && jwtUtil.isValid(token)) {
                attributes.put("userId", jwtUtil.getUserId(token));
                attributes.put("username", jwtUtil.getUsername(token));

                String path = request.getURI().getPath();
                String roomId = path.substring(path.lastIndexOf("/") + 1);
                attributes.put("roomId", roomId);

                long rid;
                try {
                    rid = Long.parseLong(roomId);
                } catch (NumberFormatException e) {
                    return false;
                }
                Long hostId = roomMapper.selectHostIdByActiveRoom(rid);
                if (hostId == null) {
                    return false;
                }
                attributes.put("hostId", hostId);
                attributes.put("roomIdLong", rid);

                return true;
            }
        }
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}
