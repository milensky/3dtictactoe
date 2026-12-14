package tictactoe.game.web.validator;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.UserService;

@Component
public class UserValidator implements Validator {

	private final UserService userService;

	public UserValidator(UserService userService) {
		this.userService = userService;
	}

	@Override
	public boolean supports(Class<?> aClass) {
		return User.class.equals(aClass);
	}

	@Override
	public void validate(Object o, Errors errors) {
		User user = (User) o;
		String username = nullToEmpty(user.getUsername());
		String password = nullToEmpty(user.getPassword());

		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "username", "NotEmpty");
		if (username.length() < 6 || username.length() > 32) {
			errors.rejectValue("username", "Size.userForm.username");
		}
		else if (userService.exists(username)) {
			errors.rejectValue("username", "Duplicate.userForm.username");
		}

		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "password", "NotEmpty");
		if (password.length() < 8 || password.length() > 32) {
			errors.rejectValue("password", "Size.userForm.password");
		}

		if (!password.equals(user.getPasswordConfirm())) {
			errors.rejectValue("passwordConfirm", "Diff.userForm.passwordConfirm");
		}
	}

	private static String nullToEmpty(String s) {
		return (s != null) ? s : "";
	}
}
