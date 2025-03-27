/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import {
	Button,
	Checkbox,
	DropdownMenu,
	DropdownMenuCheckboxItem,
	DropdownMenuContent,
	DropdownMenuLabel,
	DropdownMenuSeparator,
	DropdownMenuTrigger,
	Input,
	Label,
} from '@/components';
import { CheckedState } from '@radix-ui/react-checkbox';
import React from 'react';
import { UserxCreateDTO, UserxRole } from '../generated-skeleton-api';

type TUserFormProps = {
	user: UserxCreateDTO;
	isNewUser: boolean;
	onInputChange: (event: React.ChangeEvent<HTMLInputElement>) => void;
	onRolesChange: (event: { value: string[] }) => void;
	onUserEnabledChange: (checked: CheckedState, fieldName: string) => void;
};

/**
 * Form for creating or editing a user.
 * @param user the user to be edited
 * @param isNewUser whether the user is new
 * @param onInputChange callback when the input changes
 * @param onRolesChange callback when the roles change
 * @param onUserEnabledChange callback when the user is enabled or disabled
 */
const UserForm: React.FC<TUserFormProps> = ({ user, onInputChange, onRolesChange, onUserEnabledChange }) => {
	return (
		<div>
			<h1>
				{user.firstName} {user.lastName}
			</h1>
			<h5>
				<span className="p-text-secondary">{user.username}</span>
			</h5>
			{/* create form */}
			<div className="card p-fluid flex flex-wrap gap-3">
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="username"
						className="block font-bold"
					>
						Username
					</Label>
					<Input
						id="username"
						name="username"
						value={user.username}
						onChange={onInputChange}
						required={true}
						placeholder="Username"
					/>
				</div>
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="firstName"
						className="block font-bold"
					>
						First Name
					</Label>
					<Input
						id="firstName"
						name="firstName"
						value={user.firstName}
						onChange={onInputChange}
						placeholder="First Name"
					/>
				</div>
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="lastName"
						className="block font-bold"
					>
						Last Name
					</Label>
					<Input
						id="lastName"
						name="lastName"
						value={user.lastName}
						onChange={onInputChange}
						placeholder="Last Name"
					/>
				</div>
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="email"
						className="block font-bold"
					>
						E-Mail
					</Label>
					<Input
						id="email"
						name="email"
						value={user.email ?? ''}
						onChange={onInputChange}
						placeholder="E-Mail"
					/>
				</div>
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="password"
						className="block font-bold"
					>
						Password
					</Label>
					<Input
						id="password"
						name="password"
						value={user.password}
						onChange={onInputChange}
						placeholder="Password"
					/>
				</div>
				<div className="mb-3 flex-auto">
					<Label
						htmlFor="roles"
						className="block font-bold"
					>
						Roles
					</Label>
					<DropdownMenu>
						<DropdownMenuTrigger asChild>
							<Button
								variant="outline"
								className="w-[180px]"
							>
								{user.roles && user.roles.length > 0 ? user.roles.join(', ') : 'Select Roles'}
							</Button>
						</DropdownMenuTrigger>
						<DropdownMenuContent className="w-56">
							<DropdownMenuLabel>Roles</DropdownMenuLabel>
							<DropdownMenuSeparator />
							{Object.values(UserxRole).map((role) => (
								<DropdownMenuCheckboxItem
									key={role}
									checked={user.roles?.includes(role) ?? false}
									onCheckedChange={() => {
										const roles = user.roles ?? [];
										const isSelected = roles.includes(role);
										const updatedRoles = isSelected
											? roles.filter((r) => r !== role) // Remove role if already selected
											: [...roles, role]; // Add role if not selected
										onRolesChange({ value: updatedRoles }); // Call the handler with updated roles
									}}
								>
									{role}
								</DropdownMenuCheckboxItem>
							))}
						</DropdownMenuContent>
					</DropdownMenu>
				</div>
				<div className="mb-3 flex-auto">
					<label
						htmlFor="phone"
						className="block font-bold"
					>
						Phone
					</label>
					<Input
						id="phone"
						name="phone"
						onChange={onInputChange}
						placeholder="+43 123 1234567"
						value={user.phone ?? ''}
					></Input>
				</div>
				<div className="mb-3 flex-auto">
					<label
						htmlFor="enabled"
						className="block font-bold"
					>
						Enabled
					</label>
					<Checkbox
						id="enabled"
						name="enabled"
						style={{ float: 'right' }}
						onCheckedChange={(checked) => onUserEnabledChange(checked, 'enabled')}
						checked={user.enabled ?? false}
					></Checkbox>
				</div>
			</div>
		</div>
	);
};

export default UserForm;
