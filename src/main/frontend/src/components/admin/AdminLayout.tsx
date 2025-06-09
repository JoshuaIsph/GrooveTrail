'use client';

import { useUser } from '@/Contexts';
import { cn } from '@/lib/utils';
import { Network, Users } from 'lucide-react';
import { NavLink, Outlet } from 'react-router-dom';
import { Header } from '../general';

export default function AdminLayout() {
	const { getCurrentUser, isNetAdmin, isSysAdmin } = useUser();
	const user = getCurrentUser();

	return (
		<div className="min-h-screen bg-background">
			<Header
				user={user}
				isNetAdmin={isNetAdmin()}
				isSysAdmin={isSysAdmin()}
				isAdminPage={true}
			/>

			<main className="container mx-auto px-4 py-6 sm:px-6 lg:px-8">
				{isSysAdmin() && (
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
					</div>
				)}

				<Outlet />
			</main>
		</div>
	);
}
