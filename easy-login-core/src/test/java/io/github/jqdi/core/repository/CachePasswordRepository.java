package io.github.jqdi.core.repository;

import io.github.jqdi.easylogin.core.repository.PasswordRepository;

public class CachePasswordRepository implements PasswordRepository<String> {

	@Override
	public boolean checkPassword(String userId, String password) {
		return true;
	}

}

