/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React, { useEffect } from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useUser } from '../../Contexts/AuthenticatedUserContext';
import { LoginsRoute } from '../../routes';

/**
 * Private route component that checks if the user is authenticated. Used to protect routes.
 */
function PrivateRoute() {
	const { userIsAuthenticated } = useUser();

	enum AuthStatus {
		AUTHENTICATED = 200,
		UNAUTHENTICATED = 401,
		UNKNOWN = 0,
	}

	const [isAuthenticated, setIsAuthenticated] = React.useState<AuthStatus>(AuthStatus.UNKNOWN);
	useEffect(() => {
		const checkAuth = async () => {
			try {
				const isAuthenticated = await userIsAuthenticated();

				if (isAuthenticated) {
					setIsAuthenticated(AuthStatus.AUTHENTICATED);
				} else {
					setIsAuthenticated(AuthStatus.UNAUTHENTICATED);
				}
			} catch (error) {
				console.error('Error checking authentication:', error);
				setIsAuthenticated(AuthStatus.UNKNOWN);
			}
		};
		// eslint-disable-next-line @typescript-eslint/no-floating-promises
		checkAuth();
	});

	if (isAuthenticated === AuthStatus.UNKNOWN) {
		return (
			<div className="flex h-screen items-center justify-center">
				<div className="h-8 w-8 animate-spin rounded-full border-b-2 border-t-2 border-gray-500"></div>
			</div>
		);
	}

	return isAuthenticated === AuthStatus.AUTHENTICATED ? <Outlet /> : <Navigate to={LoginsRoute.url} />;
}

export { PrivateRoute };
