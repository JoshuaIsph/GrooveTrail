/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { Checkbox, Input, Label, rolesToPrettyName } from '@/components';
import { useUser } from '@/Contexts';
import { UserxCreateDTO, UserxRole } from '@/generated-skeleton-api';
import { CheckedState } from '@radix-ui/react-checkbox';
import React from 'react';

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
export const UserForm: React.FC<TUserFormProps> = ({
	user,
	isNewUser,
	onInputChange,
	onRolesChange,
	onUserEnabledChange,
}) => {
	const { getCurrentUser } = useUser();
	const currentUser = getCurrentUser();

	return (
		<div className="flex flex-col gap-4">
			{isNewUser && (
				<div className="flex-auto space-y-1">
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
			)}
			<div className="flex-auto space-y-1">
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
			<div className="flex-auto space-y-1">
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
			<div className="flex-auto space-y-1">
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
			{isNewUser && (
				<div className="flex-auto space-y-1">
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
			)}

			<div className="flex-auto space-y-1">
				<Label
					htmlFor="phone"
					className="block font-bold"
				>
					Phone
				</Label>
				<Input
					id="phone"
					name="phone"
					onChange={onInputChange}
					placeholder="+43 123 1234567"
					value={user.phone ?? ''}
				></Input>
			</div>

			<div className="flex-auto">
				<Label className="mb-2 block font-bold">Roles</Label>
				<div className="space-y-2">
					{Object.values(UserxRole).map((role) => {
						const roleSet = new Set(user.roles ?? []);
						const hasRole = roleSet.has(role);

						return (
							<div
								key={role}
								className="flex items-center gap-2"
							>
								<Checkbox
									disabled={user.username === currentUser.username && role === UserxRole.SYSTEM_ADMIN}
									id={`role-${role}`}
									checked={hasRole}
									onCheckedChange={() => {
										const updatedRoles = new Set(roleSet);
										if (hasRole) {
											updatedRoles.delete(role);
										} else {
											updatedRoles.add(role);
										}
										onRolesChange({ value: Array.from(updatedRoles) });
									}}
								/>
								<Label
									htmlFor={`role-${role}`}
									className="text-sm"
								>
									{rolesToPrettyName[role] ?? role}
								</Label>
							</div>
						);
					})}
				</div>
			</div>

			<div className="mt-2 flex flex-auto flex-row items-center gap-2">
				<Checkbox
					id="enabled"
					name="enabled"
					style={{ float: 'right' }}
					onCheckedChange={(checked) => onUserEnabledChange(checked, 'enabled')}
					checked={user.enabled ?? false}
				></Checkbox>
				<Label
					htmlFor="enabled"
					className="block font-bold"
				>
					Enabled
				</Label>
			</div>
		</div>
	);
};
