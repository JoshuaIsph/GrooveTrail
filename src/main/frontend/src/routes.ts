/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import { AdminPage, DashboardPage, Login, Logout, ManageUsers } from '@/views';

/**
 * Define the routes of the application.
 */

export const DashboardRoute = {
	url: '/',
	component: DashboardPage,
};

export const LoginsRoute = {
	url: '/login',
	component: Login,
};
export const LogoutsRoute = {
	url: '/logout',
	component: Logout,
};

export const AdminRoute = {
	url: '/admin/*',
	component: AdminPage,
};

export const ManageUsersRoute = {
	url: '/manage-users',
	component: ManageUsers,
};
