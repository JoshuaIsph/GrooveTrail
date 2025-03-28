/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { FooterComponent, NavbarComponent, UserTable } from '@/components';
import React from 'react';
import '../styles/App.css';

export class ManageUsers extends React.Component {
	render() {
		return (
			<div>
				<NavbarComponent />
				<UserTable />
				<FooterComponent />
			</div>
		);
	}
}
