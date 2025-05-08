/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import {
	NavigationMenu,
	NavigationMenuContent,
	NavigationMenuItem,
	NavigationMenuLink,
	NavigationMenuList,
	NavigationMenuTrigger,
} from '@/components';
import { useUser } from '@/Contexts';
import { DashboardRoute, ManageUsersRoute } from '@/routes';
import React from 'react';
import { Link } from 'react-router-dom';

/**
 * Navbar component.
 * TODO: Improve this component to make adding new menu items easier.
 */
export const NavbarComponent: React.FC = () => {
	const { isNetAdmin } = useUser();

	return (
		<NavigationMenu>
			<NavigationMenuList>
				<NavigationMenuItem>
					<NavigationMenuLink asChild>
						<Link to={DashboardRoute.url}>Home</Link>
					</NavigationMenuLink>
				</NavigationMenuItem>
				{isNetAdmin() && (
					<NavigationMenuItem>
						<NavigationMenuTrigger>Admin Submenu</NavigationMenuTrigger>
						<NavigationMenuContent>
							<ul className="gap-3 p-5 md:w-[400px] lg:w-[500px]">
								<li className="row-span-3">
									<NavigationMenuLink asChild>
										<Link to={ManageUsersRoute.url}>Manage Users</Link>
									</NavigationMenuLink>
								</li>
							</ul>
						</NavigationMenuContent>
					</NavigationMenuItem>
				)}
				<NavigationMenuItem>
					<NavigationMenuLink asChild>
						<Link to="/logout">Logout</Link>
					</NavigationMenuLink>
				</NavigationMenuItem>
			</NavigationMenuList>
		</NavigationMenu>
	);
};
