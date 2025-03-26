/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { AlertCircle, Music } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useUser } from '../Contexts/AuthenticatedUserContext';
import { LoginCrud } from '../utilities/LoginCrud';

import {
	Alert,
	AlertDescription,
	Button,
	Card,
	CardContent,
	CardDescription,
	CardFooter,
	CardHeader,
	CardTitle,
	Input,
	Label,
} from '../components';

function Login() {
	const [username, setUsername] = useState('');
	const [password, setPassword] = useState('');
	const [isLoading, setIsLoading] = useState(false);
	const [error, setError] = useState('');

	const navigate = useNavigate();

	const { login } = useUser();

	/**
	 * Handle login event and send login request to the server
	 * @param e Form event
	 *
	 * Sets error message if login fails
	 * Redirects to home page if login is successful
	 *
	 */
	const handleLogin = async (e: React.FormEvent<HTMLFormElement>) => {
		e.preventDefault();
		setIsLoading(true);
		try {
			const response = await LoginCrud.tryUserLogin({ username, password });

			login(response?.data?.bearerToken);

			if (response.status === 200) {
				await navigate('/');
			} else {
				setError('Login fehlgeschlagen. Bitte versuchen Sie es erneut.');
			}
		} catch (err: any) {
			console.error('Login fehlgeschlagen:', err);
			setError('Login fehlgeschlagen. Bitte versuchen Sie es erneut.');
		}
		setIsLoading(false);
	};

	return (
		<div className="flex min-h-screen items-center justify-center px-4">
			<div className="w-full max-w-md">
				<div className="mb-6 flex justify-center">
					<div className="flex items-center gap-2">
						<Music className="h-6 w-6 text-primary" />
						<h1 className="text-2xl font-bold">Audio Management System</h1>
					</div>
				</div>

				<Card>
					<CardHeader className="space-y-1">
						<CardTitle className="text-center text-2xl font-bold">Login</CardTitle>
						<CardDescription className="text-center">Enter your credentials to access the system</CardDescription>
					</CardHeader>
					<CardContent>
						<form
							onSubmit={(e) => void handleLogin(e)}
							className="space-y-4"
						>
							{error && (
								<Alert variant="destructive">
									<AlertCircle className="my-auto h-5 w-5" />
									<AlertDescription>{error}</AlertDescription>
								</Alert>
							)}

							<div className="space-y-2">
								<Label htmlFor="username">Username</Label>
								<Input
									id="username"
									type="text"
									placeholder="Enter your username"
									value={username}
									onChange={(e) => setUsername(e.target.value)}
									required
								/>
							</div>

							<div className="space-y-2">
								<Input
									id="password"
									type="password"
									placeholder="Enter your password"
									value={password}
									onChange={(e) => setPassword(e.target.value)}
									required
								/>
							</div>

							<Button
								type="submit"
								className="w-full"
								disabled={isLoading}
							>
								{isLoading ? 'Logging in...' : 'Login'}
							</Button>
						</form>
					</CardContent>
					<CardFooter className="flex justify-center">
						<p className="text-sm text-muted-foreground">For demo purposes, use: admin / passwd</p>
					</CardFooter>
				</Card>
			</div>
		</div>
	);
}

export default Login;
