package tictactoe.game.web.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SecurityService {

	/** Authenticates the user and stores the login in the HTTP session. */
	void autologin(String username, String password, HttpServletRequest request, HttpServletResponse response);
}
