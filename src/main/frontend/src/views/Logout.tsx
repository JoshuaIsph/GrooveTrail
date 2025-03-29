/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { useUser } from '@/Contexts';
import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

/**
 * Logout component
 */

export const Logout = () => {
	const navigate = useNavigate();
	const { logout } = useUser();

	useEffect(() => {
		const handleLogout = async () => {
			// clear user data via user context regardless of success or failure
			logout();
			// redirect to login page
			await navigate('/login');
		};
		void handleLogout();
	}, [logout, navigate]);

	return <div></div>;
};
