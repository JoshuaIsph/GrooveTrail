/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React from 'react';
import { FooterComponent } from '../components/FooterComponent';
import NavbarComponent from '../components/NavbarComponent';

class HomePage extends React.Component {
	render() {
		return (
			<div>
				<NavbarComponent />
				<div className="App">
					<header className="App-header">
						<h1>Welcome to the Skeleton Project</h1>
					</header>
				</div>
				<FooterComponent />
			</div>
		);
	}
}

export default HomePage;
