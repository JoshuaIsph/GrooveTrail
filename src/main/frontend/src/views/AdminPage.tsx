import { NetDetailsPage, NetsPage, UserTable } from '@/components';
import AdminLayout from '@/components/admin/AdminLayout';
import { useUser } from '@/Contexts';
import { UserxRole } from '@/generated-skeleton-api';
import { Navigate, Route, Routes } from 'react-router-dom';

export function AdminPage() {
	const { getCurrentUser } = useUser();
	const currentUser = getCurrentUser();

	return (
		<div className="">
			<Routes>
				<Route element={<AdminLayout />}>
					<Route
						index
						element={
							<Navigate
								to="networks"
								replace
							/>
						}
					/>
					<Route
						path="networks"
						element={<NetsPage />}
					/>
					<Route
						path="networks/:id"
						element={<NetDetailsPage />}
					/>

					{currentUser.roles?.includes(UserxRole.SYSTEM_ADMIN) && (
						<Route
							path="users"
							element={<UserTable />}
						/>
					)}
				</Route>
			</Routes>
		</div>
	);
}
