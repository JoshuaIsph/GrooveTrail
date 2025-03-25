import { UserxRole } from '@/generated-skeleton-api';
import { Navigate, Outlet } from 'react-router-dom';
import { useUser } from '../../Contexts/AuthenticatedUserContext';
import { HomePageRoute } from '../../routes';

type TRoleProtectedRouteProps = {
	roles: UserxRole[];
	matchAll?: boolean;
};

function RoleProtectedRoute({ roles, matchAll }: TRoleProtectedRouteProps) {
	const { isRole } = useUser();

	return isRole(roles, matchAll) ? (
		<Outlet />
	) : (
		<Navigate to={HomePageRoute.url} />
	);
}

export { RoleProtectedRoute };
