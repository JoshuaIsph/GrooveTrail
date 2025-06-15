/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { closeNotificationStream } from '@/components';
import { BEARER_TOKEN_LOCAL_STORAGE_KEY } from '@/config';
import { UserxControllerApi, UserxDTO, UserxRole } from '@/generated-skeleton-api';
import { jwtDecode, JwtPayload } from 'jwt-decode';
import React, { createContext, useContext, useState } from 'react';

/**
 * A context allows us to access the current user from any component in the component tree.
 * This is useful for components that need to know the current user, but are not directly
 * connected to the component that manages the current user state.
 * For more information, please refer to the React documentation:
 * https://react.dev/learn/passing-data-deeply-with-context
 */

/**
 * The TUserContext defines the shape of the context object, which is used to provide
 * the current user state to the components in the component tree.
 */
type TUserContext = {
	getCurrentUser: () => UserxDTO;
	login: (token: string) => void;
	logout: () => void;
	error: Error | null;
	isAuthenticated: boolean;
	isRole: (roles: UserxRole[], matchAll?: boolean) => boolean;
	isSysAdmin: () => boolean;
	isNetAdmin: () => boolean;
	isNetUser: () => boolean;
	userIsAuthenticated: () => boolean | Promise<boolean>;
};

// Create a new context object
// eslint-disable-next-line react-refresh/only-export-components
export const UserContext = createContext<TUserContext | null>(null);

type TCustomJwtPayload = JwtPayload & {
	roles: string[];
	name: string;
	username: string;
};

/**
 * The UserProvider component is a wrapper component that provides the current user state
 * to all components in the component tree.
 * It also provides functions to update the current user state.
 *
 * @param children The child components of the UserProvider
 * @returns The UserContext.Provider component
 */
export function UserProvider({ children }: Readonly<{ children: React.ReactNode }>) {
	// States the UserProvider manages
	// Docs: https://react.dev/reference/react/useState

	const getCurrentBearerFromLocalStorage = () => localStorage.getItem(BEARER_TOKEN_LOCAL_STORAGE_KEY);

	const [error, setError] = useState<Error | null>(null);
	const [isAuthenticated, setIsAuthenticated] = useState(getCurrentBearerFromLocalStorage() !== null);
	/**
	 * Logout the current user by removing the bearer token from the state and local storage. Note
	 * that this does not actually invalidate the token on the server side. It only removes the
	 * token from the client side.
	 */
	const logout = () => {
		localStorage.removeItem(BEARER_TOKEN_LOCAL_STORAGE_KEY);
		document.cookie = 'jwt=; Path=/; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Secure; SameSite=None';
		closeNotificationStream();
		setIsAuthenticated(false);
	};

	/**
	 * Get the current user by decoding the bearer token stored in the local storage.
	 */
	function getCurrentUser(): UserxDTO {
		const storedBearerToken = getCurrentBearerFromLocalStorage();
		if (!storedBearerToken || storedBearerToken === '') {
			return {};
		}
		const decoded = jwtDecode<TCustomJwtPayload>(storedBearerToken);

		return {
			username: decoded.username,
			firstName: decoded.name.split(' ')[0],
			lastName: decoded.name.split(' ')[1],
			email: '',
			phone: '',
			enabled: true,
			roles: new Set(decoded.roles.map((role) => role as UserxRole)),
		};
	}

	async function userIsAuthenticated() {
		const storedBearerToken = getCurrentBearerFromLocalStorage();
		if (!storedBearerToken || storedBearerToken === '') {
			setIsAuthenticated(false);
			return false;
		}

		const decodedUser = jwtDecode<TCustomJwtPayload>(storedBearerToken);

		if (Date.now() >= decodedUser.exp! * 1000) {
			console.log('JWT Token expired at ' + decodedUser.exp! * 1000);
			logout();
			return false;
		}

		const authenticationController = new UserxControllerApi();
		const authenticationStatus = await authenticationController.getCurrentUser().then((response) => response.status);

		if (authenticationStatus === 200) {
			return true;
		} else {
			setError(new Error('Authentication failed'));
			logout();
			return false;
		}
	}

	function isRole(roles: UserxRole[], matchAll = true): boolean {
		const userRoles = getCurrentUser().roles;

		if (!(userRoles instanceof Set)) return false;

		if (matchAll) {
			return roles.every((role) => userRoles.has(role));
		} else {
			return roles.some((role) => userRoles.has(role));
		}
	}

	function isSysAdmin() {
		const roles = getCurrentUser().roles;
		return roles instanceof Set && roles.has(UserxRole.SYSTEM_ADMIN);
	}

	function isNetAdmin() {
		const roles = getCurrentUser().roles;
		return roles instanceof Set && roles.has(UserxRole.NET_ADMIN);
	}

	function isNetUser() {
		const roles = getCurrentUser().roles;
		return roles instanceof Set && roles.has(UserxRole.NET_USER);
	}

	/**
	 * Login the user by setting the bearer token in the state and local storage.
	 * @param token The bearer token to set
	 */
	const login = (token: string) => {
		localStorage.setItem(BEARER_TOKEN_LOCAL_STORAGE_KEY, token);
		document.cookie = `jwt=${token}; Path=/; Secure; SameSite=None`;
		setIsAuthenticated(true);
	};
	return (
		<UserContext.Provider
			value={{
				getCurrentUser,
				login,
				logout,
				error,
				isAuthenticated,
				isRole,
				isSysAdmin,
				isNetAdmin,
				isNetUser,
				userIsAuthenticated,
			}}
		>
			{children}
		</UserContext.Provider>
	);
}

/**
 * A custom hook that provides access to the current user state.
 * This hook can be used in any component that is a child of the UserProvider.
 *
 * @returns The current user state and functions to update the current user state
 */
// eslint-disable-next-line react-refresh/only-export-components
export function useUser() {
	const context = useContext(UserContext);
	if (!context) {
		throw new Error('useUser must be used within a UserProvider');
	}
	return context;
}
