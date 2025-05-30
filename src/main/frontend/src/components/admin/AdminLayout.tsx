'use client';

import { useUser } from '@/Contexts';
import { cn } from '@/lib/utils';
import { DashboardRoute } from '@/routes';
import { ArrowLeft, Network, Shield, Users } from 'lucide-react';
import { Link, NavLink, Outlet } from 'react-router-dom';

export default function AdminLayout() {
	const { isSysAdmin } = useUser();

	return (
		<div className="space-y-6">
			<div className="flex items-center gap-2">
				<Link
					className="mr-2 h-5 w-5"
					to={DashboardRoute.url}
				>
					<ArrowLeft className="h-5 w-5" />
				</Link>
				<Shield className="h-5 w-5 text-destructive" />
				<h1 className="text-2xl font-bold">System Administration</h1>
			</div>

			<div className="mb-4 flex gap-4 border-b">
				<NavLink
					to="/admin/networks"
					className={({ isActive }) =>
						cn(
							'pb-2 text-sm font-medium transition-colors hover:text-primary',
							isActive ? 'border-b-2 border-primary text-primary' : 'text-muted-foreground'
						)
					}
				>
					<Network className="mr-1 inline-block h-4 w-4" />
					Networks
				</NavLink>
				{isSysAdmin() && (
					<NavLink
						to="/admin/users"
						className={({ isActive }) =>
							cn(
								'pb-2 text-sm font-medium transition-colors hover:text-primary',
								isActive ? 'border-b-2 border-primary text-primary' : 'text-muted-foreground'
							)
						}
					>
						<Users className="mr-1 inline-block h-4 w-4" />
						Users
					</NavLink>
				)}
			</div>

			<Outlet />
		</div>
	);
}
