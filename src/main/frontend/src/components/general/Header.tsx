import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Button } from '@/components/ui/button';
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuSeparator,
	DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { UserxDTO } from '@/generated-skeleton-api';
import { DashboardRoute } from '@/routes';
import { Home, LogOut, Shield } from 'lucide-react';
import { Link } from 'react-router-dom';

type TDashboardHeaderProps = {
	user: UserxDTO | null;
	isNetAdmin: boolean;
	isSysAdmin?: boolean;
	isAdminPage?: boolean;
};

export function Header({ user, isNetAdmin, isSysAdmin = false, isAdminPage = false }: TDashboardHeaderProps) {
	const userName = user?.firstName + ' ' + user?.lastName;

	return (
		<header className="sticky top-0 z-10 border-b bg-background">
			<div className="container mx-auto flex items-center justify-between px-4 py-4 sm:px-6 lg:px-8">
				<h1 className="flex flex-row items-center gap-1 text-xl font-bold">
					{isAdminPage && (
						<Link
							className="mr-2 rounded-md border p-2 hover:bg-muted"
							to={DashboardRoute.url}
						>
							<Home className="h-5 w-5" />
						</Link>
					)}
					Audio Management System
					{isAdminPage && <Shield className="h-5 w-5 text-destructive" />}
				</h1>
				<DropdownMenu>
					<DropdownMenuTrigger asChild>
						<Button
							variant="ghost"
							size="icon"
							className="rounded-full"
						>
							<Avatar>
								<AvatarImage
									src="/placeholder.svg"
									alt="User"
								/>
								<AvatarFallback>
									{user?.firstName?.charAt(0) ?? user?.username?.charAt(0).toUpperCase() ?? '?'}
									{user?.lastName?.charAt(0) ?? user?.username?.charAt(1).toUpperCase() ?? '?'}
								</AvatarFallback>
							</Avatar>
						</Button>
					</DropdownMenuTrigger>
					<DropdownMenuContent align="end">
						<div className="px-2 py-1.5 text-sm font-medium">{userName ?? user?.username ?? 'Unknown'}</div>
						{(isNetAdmin || isSysAdmin) && (
							<>
								<DropdownMenuSeparator />
								<DropdownMenuItem asChild>
									<Link to="/admin">
										<Shield className="mr-2 h-4 w-4 text-destructive" />
										Admin Dashboard
									</Link>
								</DropdownMenuItem>
							</>
						)}
						<DropdownMenuSeparator />
						<DropdownMenuItem asChild>
							<Link to="/logout">
								<LogOut className="mr-2 h-4 w-4" />
								Logout
							</Link>
						</DropdownMenuItem>
					</DropdownMenuContent>
				</DropdownMenu>
			</div>
		</header>
	);
}
