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
import React from 'react';
import { Link } from 'react-router-dom';
import { useUser } from '../Contexts/AuthenticatedUserContext';
import { HomePageRoute, ManageUsersRoute } from '../routes';

/**
 * Navbar component.
 * TODO: Improve this component to make adding new menu items easier.
 */
const NavbarComponent: React.FC = () => {
	const { isAdmin } = useUser();

	return (
		<NavigationMenu>
			<NavigationMenuList>
				<NavigationMenuItem>
					<Link to={HomePageRoute.url}>
						<NavigationMenuLink>Home</NavigationMenuLink>
					</Link>
				</NavigationMenuItem>
				{isAdmin() && (
					<NavigationMenuItem>
						<NavigationMenuTrigger>Admin Submenu</NavigationMenuTrigger>
						<NavigationMenuContent>
							<ul className="gap-3 p-6 md:w-[400px] lg:w-[500px]">
								<li className="row-span-3">
									<NavigationMenuLink asChild>
										<a
											className="from-muted/50 flex h-full w-full select-none flex-col justify-end rounded-md bg-gradient-to-b to-muted p-6 no-underline outline-none focus:shadow-md"
											href={ManageUsersRoute.url}
										>
											Manage Users
										</a>
									</NavigationMenuLink>
								</li>
							</ul>
						</NavigationMenuContent>
					</NavigationMenuItem>
				)}
				<NavigationMenuItem>
					<Link to="/logout">
						<NavigationMenuLink>Logout</NavigationMenuLink>
					</Link>
				</NavigationMenuItem>
			</NavigationMenuList>
		</NavigationMenu>
	);
};

export default NavbarComponent;
