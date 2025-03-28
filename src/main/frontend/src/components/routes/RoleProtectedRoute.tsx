import { useUser } from '@/Contexts';
import { UserxRole } from '@/generated-skeleton-api';
import { HomePageRoute } from '@/routes';
import { Navigate, Outlet } from 'react-router-dom';

type TRoleProtectedRouteProps = {
	roles: UserxRole[];
	matchAll?: boolean;
};

function RoleProtectedRoute({ roles, matchAll }: TRoleProtectedRouteProps) {
	const { isRole } = useUser();

	return isRole(roles, matchAll) ? <Outlet /> : <Navigate to={HomePageRoute.url} />;
}

export { RoleProtectedRoute };
