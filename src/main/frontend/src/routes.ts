/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import { HomePage, Login, Logout, ManageUsers } from '@/views';

/**
 * Define the routes of the application.
 */

export const HomePageRoute = {
	url: '/',
	component: HomePage,
};

export const ManageUsersRoute = {
	url: '/manage-users',
	component: ManageUsers,
};
export const LoginsRoute = {
	url: '/login',
	component: Login,
};
export const LogoutsRoute = {
	url: '/logout',
	component: Logout,
};
