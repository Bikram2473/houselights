// The rules for a new password. Keep them the same as PasswordRules.java in the backend.
export const passwordRules = [
    { text: 'At least 8 characters', test: /.{8,}/ },
    { text: 'A capital letter', test: /\p{Lu}/u },
    { text: 'A small letter', test: /\p{Ll}/u },
    { text: 'A number', test: /\d/ },
    { text: 'A symbol, such as ! @ or #', test: /[^\p{L}\p{N}\s]/u },
]