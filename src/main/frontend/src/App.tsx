/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
//import 'primereact/resources/themes/lara-light-cyan/theme.css';
import React, { Suspense } from 'react';
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { UserProvider } from './Contexts/AuthenticatedUserContext';
import { PrivateRoute, RoleProtectedRoute } from './components';
import { UserxRole } from './generated-skeleton-api';
import { HomePageRoute, LoginsRoute, LogoutsRoute, ManageUsersRoute } from './routes';
import './styles/App.css';

const App: React.FC = () => {
	return (
		// Wrap the application in the UserProvider, which allows to access the authenticated user
		<UserProvider>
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
								path={HomePageRoute.url}
								Component={HomePageRoute.component}
							/>

							<Route
								path={LogoutsRoute.url}
								Component={LogoutsRoute.component}
							/>

							{/* Role Protected Routes */}
							<Route
								element={
									<RoleProtectedRoute
										roles={[UserxRole.ADMIN, UserxRole.MANAGER]}
										matchAll={false}
									/>
								}
							>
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
