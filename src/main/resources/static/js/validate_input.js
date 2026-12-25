function validateEmail() {
    let email = document.getElementById("email").value;
    let emailError = document.getElementById("emailError");
    
    if (email.trim() === "") {
        emailError.textContent = "Email is required";
        return false;
    }
    emailError.textContent = "";
    return true;
}

function validatePassword() {
    let password = document.getElementById("password").value;
    let passwordError = document.getElementById("passwordError");
    
    if (password.trim() === "") {
        passwordError.textContent = "Password is required";
        return false;
    }
    passwordError.textContent = "";
    return true;
}

function formSubmit() {
    let valid = true;
	if (!validateEmail()){
		document.getElementById("emailError").textContent = "Email is required..."
		valid = false
	}
	if (!validatePassword()){
			document.getElementById("passwordError").textContent = "Password is required..."
			valid = false
	}
	
	return valid;	
}






