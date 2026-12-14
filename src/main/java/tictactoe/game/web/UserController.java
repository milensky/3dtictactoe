package tictactoe.game.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.SecurityService;
import tictactoe.game.web.service.UserService;
import tictactoe.game.web.validator.UserValidator;

@Controller
public class UserController {

	private final UserService userService;

	private final SecurityService securityService;

	private final UserValidator userValidator;

	public UserController(UserService userService, SecurityService securityService, UserValidator userValidator) {
		this.userService = userService;
		this.securityService = securityService;
		this.userValidator = userValidator;
	}

	@GetMapping("/registration")
	public String registration(Model model) {
		model.addAttribute("userForm", new User());
		return "registration";
	}

	@PostMapping("/registration")
	public String registration(@ModelAttribute("userForm") User userForm, BindingResult bindingResult,
			HttpServletRequest request, HttpServletResponse response) {
		userValidator.validate(userForm, bindingResult);
		if (bindingResult.hasErrors()) {
			return "registration";
		}
		String rawPassword = userForm.getPassword();
		userService.save(userForm);
		securityService.autologin(userForm.getUsername(), rawPassword, request, response);
		return "redirect:/game";
	}

	@GetMapping("/login")
	public String login(Model model, @RequestParam(required = false) String error,
			@RequestParam(required = false) String logout) {
		if (error != null) {
			model.addAttribute("error", "Your username and password is invalid.");
		}
		if (logout != null) {
			model.addAttribute("message", "You have been logged out successfully.");
		}
		return "login";
	}

	@GetMapping({ "/", "/welcome" })
	public String welcome() {
		return "redirect:/game";
	}
}
