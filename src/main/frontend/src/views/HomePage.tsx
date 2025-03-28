/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { FooterComponent, NavbarComponent } from '@/components';
import React from 'react';

export class HomePage extends React.Component {
	render() {
		return (
			<div>
				<NavbarComponent />

				<div className="text-center">
					<header className="flex h-full min-h-[100vh] flex-col items-center justify-center bg-[#f6f6f6] text-[calc(10px+2vmin)]">
						<h1>Welcome to the Skeleton Project</h1>
					</header>
				</div>
				<FooterComponent />
			</div>
		);
	}
}
