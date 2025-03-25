/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React from 'react';
import NavbarComponent from '../components/NavbarComponent';
import { FooterComponent } from '../components/FooterComponent';

class HomePage extends React.Component {
	render() {
		return (
			<div>
				<NavbarComponent />
				<div className="App">
					<header className="App-header"></header>
				</div>
				<FooterComponent />
			</div>
		);
	}
}

export default HomePage;
