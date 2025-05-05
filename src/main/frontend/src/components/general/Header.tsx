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
import { LogOut, Settings, Shield, User } from 'lucide-react';
import { Link } from 'react-router-dom';

type TDashboardHeaderProps = {
	user: UserxDTO | null;
	isNetAdmin: boolean;
};

export function Header({ user, isNetAdmin }: TDashboardHeaderProps) {
	const userName = user?.firstName + ' ' + user?.lastName;

	return (
		<header className="sticky top-0 z-10 border-b bg-background">
			<div className="container mx-auto flex items-center justify-between px-4 py-4 sm:px-6 lg:px-8">
				<h1 className="text-xl font-bold">Audio Management System</h1>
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
						<DropdownMenuSeparator />
						<DropdownMenuItem>
							<User className="mr-2 h-4 w-4" />
							Profile
						</DropdownMenuItem>
						<DropdownMenuItem>
							<Settings className="mr-2 h-4 w-4" />
							Settings
						</DropdownMenuItem>
						{isNetAdmin && (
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
