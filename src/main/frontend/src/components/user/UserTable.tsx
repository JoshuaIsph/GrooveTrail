/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React, { useEffect, useState } from 'react';

import {
	Button,
	DeleteDialog,
	DropdownMenu,
	DropdownMenuCheckboxItem,
	DropdownMenuContent,
	DropdownMenuTrigger,
	rolesToPrettyName,
	UserDialog,
	UserList,
} from '@/components';
import { AdminControllerApi, UserxCreateDTO, UserxDTO, UserxRole } from '@/generated-skeleton-api';
import { createUserxRoleArrayFromStrings } from '@/utilities';
import { CheckedState } from '@radix-ui/react-checkbox';
import { ChevronDown, Plus } from 'lucide-react';

const allRoles = Object.values(UserxRole);

export const UserTable = () => {
	const [users, setUsers] = useState<UserxDTO[]>([]);
	const [loading, setLoading] = useState<boolean>(true);
	const [selectedUser, setSelectedUser] = useState<UserxDTO | UserxCreateDTO | null>(null);
	const [isNewUser, setIsNewUser] = useState<boolean>(false);
	const [dialogVisible, setDialogVisible] = useState<boolean>(false);
	const [deleteDialogVisible, setDeleteDialogVisible] = useState<boolean>(false);

	useEffect(() => {
		const fetchUsers = async () => {
			try {
				const adminControllerApi = new AdminControllerApi();
				const userxData = await adminControllerApi.getAllUsers({
					withCredentials: true,
				});
				console.log('Users:', userxData);
				setUsers(userxData.data);
			} catch (error: any) {
				console.error('Error fetching users:', error);
			} finally {
				setLoading(false);
			}
		};
		void fetchUsers();
	}, []);

	const validateUser = (user: UserxDTO | null): boolean => {
		if (!user) return false;
		return user.firstName !== '' && user.lastName !== '' && user.username !== '';
	};

	const handleSubmit = async () => {
		if (!validateUser(selectedUser)) {
			// Display an error message or handle the validation error
			console.error('Please fill out all required fields.');
			return;
		}

		if (isNewUser) {
			await createUser();
		} else {
			await updateUser();
		}
		hideDialog();
	};

	const createUser = async () => {
		if (!selectedUser) return;

		const userToCreate = selectedUser as UserxCreateDTO;

		if (userToCreate.password === undefined) {
			return;
		}

		try {
			const adminControllerAPI = new AdminControllerApi();
			const newUser: UserxCreateDTO = await adminControllerAPI
				.createUser({ userxCreateDTO: userToCreate })
				.then((response) => response.data);
			setUsers([...users, newUser]);
		} catch (error: any) {
			console.error('Error saving user:', error);
			// Add toast message for error
		}
	};

	const updateUser = async () => {
		if (!selectedUser) return;

		// assert type of selectedUser to UserxDTO
		const userToUpdate = selectedUser as UserxDTO;

		if (userToUpdate.id === undefined) return;

		try {
			const adminControllerAPI = new AdminControllerApi();
			const updatedUser = await adminControllerAPI
				.updateUser({
					userxDTO: userToUpdate,
					id: userToUpdate.id,
				})
				.then((response) => response.data);
			setUsers(users.map((user: UserxDTO) => (user.id === updatedUser.id ? updatedUser : user)));
			hideDialog();
		} catch (error: any) {
			console.error('Error updating user:', error);
		}
	};

	const deleteUser = async () => {
		if (!selectedUser) return;

		const userToDelete = selectedUser as UserxDTO;

		if (userToDelete.id === undefined) return;

		try {
			const adminControllerAPI = new AdminControllerApi();
			await adminControllerAPI.deleteUser({ id: userToDelete.id });
			setUsers(users.filter((user: UserxDTO) => user.id !== userToDelete.id));
			hideDialog();
		} catch (error) {
			console.error('Error deleting user:', error);
			// TODO: Add toast message for error
		}
		setDeleteDialogVisible(false);
	};

	const openDeleteDialog = (user: UserxDTO) => {
		setSelectedUser(user);
		setDeleteDialogVisible(true);
	};

	const openEditDialog = (user: UserxDTO) => {
		setSelectedUser(user);
		setIsNewUser(false);
		showDialog();
	};

	const openNewUserDialog = () => {
		const newUser: UserxCreateDTO = {
			username: '',
			firstName: '',
			lastName: '',
			email: '',
			phone: '',
			enabled: true,
			roles: [],
			password: '',
		};
		setSelectedUser(newUser);
		showDialog();
		setIsNewUser(true);
	};

	const showDialog = () => {
		setDialogVisible(true);
	};

	const hideDialog = () => {
		setDialogVisible(false);
	};

	const handleInputChange = (event: React.ChangeEvent<HTMLInputElement>) => {
		if (!selectedUser) return;

		const { name, value } = event.target;

		setSelectedUser({ ...selectedUser, [name]: value });
	};

	const handleUserEnabledChange = (checked: CheckedState, fieldName: string) => {
		if (!selectedUser) return;
		setSelectedUser({ ...selectedUser, [fieldName]: checked });
	};

	const handleRolesChange = (event: { value: string[] }) => {
		if (!selectedUser) return;

		const roles = createUserxRoleArrayFromStrings(event.value);

		setSelectedUser({ ...selectedUser, roles: roles });
	};

	const [selectedRoles, setSelectedRoles] = useState<string[]>(allRoles);
	const [filteredUsers, setFilteredUsers] = useState<UserxDTO[]>(users);

	useEffect(() => {
		if (selectedRoles.length === 0) {
			setFilteredUsers([]);
		} else {
			setFilteredUsers(users.filter((user) => user?.roles?.some((role) => selectedRoles.includes(role))));
		}
	}, [selectedRoles, users]);

	const toggleRole = (role: string, checked: boolean) => {
		setSelectedRoles((prev) => (checked ? [...prev, role] : prev.filter((r) => r !== role)));
	};

	return (
		<div className="flex flex-col gap-4">
			<div className="flex flex-row items-center justify-between">
				<Button
					className="w-fit"
					onClick={openNewUserDialog}
				>
					<Plus />
					Add New User
				</Button>

				<DropdownMenu>
					<DropdownMenuTrigger asChild>
						<Button
							variant="outline"
							className="ml-auto"
						>
							Roles to show <ChevronDown className="ml-2 h-4 w-4" />
						</Button>
					</DropdownMenuTrigger>
					<DropdownMenuContent align="end">
						{allRoles.map((role) => (
							<DropdownMenuCheckboxItem
								key={role}
								className="capitalize"
								checked={selectedRoles.includes(role)}
								onCheckedChange={(value) => toggleRole(role, value)}
							>
								{rolesToPrettyName[role] ?? role}
							</DropdownMenuCheckboxItem>
						))}
					</DropdownMenuContent>
				</DropdownMenu>
			</div>

			<UserList
				users={filteredUsers}
				loading={loading}
				onEditUser={openEditDialog}
				onDeleteUser={openDeleteDialog}
			/>

			<UserDialog
				visible={dialogVisible}
				user={selectedUser}
				isNewUser={isNewUser}
				onHide={hideDialog}
				onSubmit={() => {
					handleSubmit().catch(console.error);
				}}
				onInputChange={handleInputChange}
				onRolesChange={handleRolesChange}
				onUserEnabledChange={handleUserEnabledChange}
			/>
			<DeleteDialog
				visible={deleteDialogVisible}
				onHide={() => setDeleteDialogVisible(false)}
				onDelete={() => {
					deleteUser().catch(console.error);
				}}
				user={selectedUser}
			/>
		</div>
	);
};
