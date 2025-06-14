/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
//import 'primereact/resources/themes/lara-light-cyan/theme.css';
import { NotificationListener, PrivateRoute, RoleProtectedRoute } from '@/components';
import { UserProvider } from '@/Contexts';
import { UserxRole } from '@/generated-skeleton-api';
import { AdminRoute, DashboardRoute, LoginsRoute, LogoutsRoute, ManageUsersRoute } from '@/routes';
import React, { Suspense } from 'react';
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { Toaster } from 'sonner';

const App: React.FC = () => {
	return (
		// Wrap the application in the UserProvider, which allows to access the authenticated user
		<UserProvider>
			<Toaster
				richColors
				closeButton
			/>
			<NotificationListener />
			<Suspense fallback={<div>Loading...</div>}>
				<BrowserRouter>
					<Routes>
						<Route
							path={LoginsRoute.url}
							Component={LoginsRoute.component}
						/>
						{/* Authentication Protected Routes */}
						<Route element={<PrivateRoute />}>
							<Route
								path={LogoutsRoute.url}
								Component={LogoutsRoute.component}
							/>

							<Route
								path={DashboardRoute.url}
								Component={DashboardRoute.component}
							/>
							{/* Role Protected Routes */}
							<Route
								element={
									<RoleProtectedRoute
										roles={[UserxRole.NET_ADMIN, UserxRole.SYSTEM_ADMIN]}
										matchAll={false}
									/>
								}
							>
								<Route
									path={AdminRoute.url}
									Component={AdminRoute.component}
								/>

								<Route
									path={ManageUsersRoute.url}
									Component={ManageUsersRoute.component}
								/>
							</Route>
						</Route>
					</Routes>
				</BrowserRouter>
			</Suspense>
		</UserProvider>
	);
};

export default App;
