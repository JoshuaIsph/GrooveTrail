/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import 'primereact/resources/themes/lara-light-cyan/theme.css';
import React from 'react';
import { FooterComponent } from '../components/FooterComponent';
import NavbarComponent from '../components/NavbarComponent';
import UserTableComponent from '../components/UserTableComponent';
import '../styles/App.css';

class ManageUsers extends React.Component {
	render() {
		return (
			<div>
				<NavbarComponent />
				<UserTableComponent />
				<FooterComponent />
			</div>
		);
	}
}

export default ManageUsers;
