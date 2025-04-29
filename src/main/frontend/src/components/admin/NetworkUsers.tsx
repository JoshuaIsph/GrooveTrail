import { Check, Plus, Search, Shield, Trash2, UserPlus, X } from 'lucide-react';
import { useEffect, useState } from 'react';
import {
	Avatar,
	AvatarFallback,
	AvatarImage,
	Badge,
	Button,
	Dialog,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	ScrollArea,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from '../ui';

type TUser = {
	id: string;
	name: string;
	email: string;
	role: 'admin' | 'manager' | 'user';
	avatar?: string;
};

type TNetworkUsersProps = {
	networkId: string;
};

export default function NetworkUsers({ networkId }: TNetworkUsersProps) {
	// Mock data - in a real app, this would be fetched from an API
	const [users, setUsers] = useState<TUser[]>([]);

	useEffect(() => {
		const newUsers: TUser[] = [
			...(networkId === 'network-1'
				? ([
						{ id: 'user-1', name: 'John Doe', email: 'john@example.com', role: 'admin' },
						{ id: 'user-2', name: 'Jane Smith', email: 'jane@example.com', role: 'manager' },
						{ id: 'user-3', name: 'Bob Johnson', email: 'bob@example.com', role: 'user' },
					] as const)
				: []),
			...(networkId === 'network-2'
				? ([
						{ id: 'user-4', name: 'Alice Williams', email: 'alice@example.com', role: 'manager' },
						{ id: 'user-5', name: 'Charlie Brown', email: 'charlie@example.com', role: 'user' },
					] as const)
				: []),
			...(networkId === 'network-3'
				? ([
						{ id: 'user-6', name: 'David Miller', email: 'david@example.com', role: 'manager' },
						{ id: 'user-7', name: 'Eva Davis', email: 'eva@example.com', role: 'user' },
						{ id: 'user-8', name: 'Frank Wilson', email: 'frank@example.com', role: 'user' },
					] as const)
				: []),
		];

		setUsers(newUsers);
	}, [networkId]);

	const [showAddUserDialog, setShowAddUserDialog] = useState(false);
	const [searchQuery, setSearchQuery] = useState('');
	const [selectedRole, setSelectedRole] = useState<string>('user');

	// Mock available users that can be added to the network
	const [availableUsers, setAvailableUsers] = useState<TUser[]>([
		{ id: 'user-9', name: 'Grace Taylor', email: 'grace@example.com', role: 'user' },
		{ id: 'user-10', name: 'Henry Clark', email: 'henry@example.com', role: 'user' },
		{ id: 'user-11', name: 'Ivy Martin', email: 'ivy@example.com', role: 'user' },
		{ id: 'user-12', name: 'Jack Thompson', email: 'jack@example.com', role: 'user' },
	]);

	const [selectedUsers, setSelectedUsers] = useState<string[]>([]);

	const handleAddUsers = () => {
		const usersToAdd = availableUsers.filter((user) => selectedUsers.includes(user.id));

		// Update the role for the selected users
		const updatedUsersToAdd = usersToAdd.map((user) => ({
			...user,
			role: selectedRole as 'admin' | 'manager' | 'user',
		}));

		setUsers([...users, ...updatedUsersToAdd]);
		setAvailableUsers(availableUsers.filter((user) => !selectedUsers.includes(user.id)));
		setSelectedUsers([]);
		setShowAddUserDialog(false);
	};

	const handleRemoveUser = (userId: string) => {
		const userToRemove = users.find((user) => user.id === userId);
		if (userToRemove) {
			setUsers(users.filter((user) => user.id !== userId));
			setAvailableUsers([...availableUsers, userToRemove]);
		}
	};

	const handleRoleChange = (userId: string, newRole: string) => {
		setUsers(
			users.map((user) => (user.id === userId ? { ...user, role: newRole as 'admin' | 'manager' | 'user' } : user))
		);
	};

	const filteredAvailableUsers = availableUsers.filter(
		(user) =>
			user.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
			user.email.toLowerCase().includes(searchQuery.toLowerCase())
	);

	return (
		<div className="space-y-4">
			<div className="flex items-center justify-between">
				<h3 className="text-lg font-medium">Users with Access to this Network</h3>
				<Button onClick={() => setShowAddUserDialog(true)}>
					<UserPlus className="mr-2 h-4 w-4" />
					Add Users
				</Button>
			</div>

			<Table>
				<TableHeader>
					<TableRow>
						<TableHead>User</TableHead>
						<TableHead>Role</TableHead>
						<TableHead className="w-[100px]">Actions</TableHead>
					</TableRow>
				</TableHeader>
				<TableBody>
					{users.map((user) => (
						<TableRow key={user.id}>
							<TableCell>
								<div className="flex items-center gap-2">
									<Avatar className="h-8 w-8">
										<AvatarImage
											src={user.avatar ?? '/placeholder.svg'}
											alt={user.name}
										/>
										<AvatarFallback>{user.name.charAt(0)}</AvatarFallback>
									</Avatar>
									<div>
										<div className="font-medium">{user.name}</div>
										<div className="text-sm text-muted-foreground">{user.email}</div>
									</div>
								</div>
							</TableCell>
							<TableCell>
								<Select
									disabled={user.role === 'admin'}
									defaultValue={user.role}
									onValueChange={(value) => handleRoleChange(user.id, value)}
								>
									<SelectTrigger className="w-[130px]">
										<SelectValue />
									</SelectTrigger>
									<SelectContent>
										<SelectItem value="admin">
											<div className="flex items-center">
												<Shield className="mr-2 h-3.5 w-3.5 text-destructive" />
												Admin
											</div>
										</SelectItem>
										<SelectItem value="manager">Manager</SelectItem>
										<SelectItem value="user">User</SelectItem>
									</SelectContent>
								</Select>
							</TableCell>
							<TableCell>
								{user.role !== 'admin' && (
									<Button
										variant="ghost"
										size="icon"
										onClick={() => handleRemoveUser(user.id)}
									>
										<Trash2 className="h-4 w-4 text-destructive" />
									</Button>
								)}
							</TableCell>
						</TableRow>
					))}
				</TableBody>
			</Table>

			<Dialog
				open={showAddUserDialog}
				onOpenChange={setShowAddUserDialog}
			>
				<DialogContent className="sm:max-w-md">
					<DialogHeader>
						<DialogTitle>Add Users to Network</DialogTitle>
					</DialogHeader>
					<div className="space-y-4 py-2">
						<div className="flex items-center space-x-2">
							<div className="grid flex-1 gap-2">
								<Label htmlFor="search-users">Search Users</Label>
								<div className="relative">
									<Search className="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
									<Input
										id="search-users"
										placeholder="Search by name or email"
										className="pl-8"
										value={searchQuery}
										onChange={(e) => setSearchQuery(e.target.value)}
									/>
								</div>
							</div>
						</div>

						<div className="space-y-2">
							<Label>Assign Role</Label>
							<Select
								defaultValue="user"
								onValueChange={setSelectedRole}
							>
								<SelectTrigger>
									<SelectValue />
								</SelectTrigger>
								<SelectContent>
									<SelectItem value="admin">
										<div className="flex items-center">
											<Shield className="mr-2 h-3.5 w-3.5 text-destructive" />
											Admin
										</div>
									</SelectItem>
									<SelectItem value="manager">Manager</SelectItem>
									<SelectItem value="user">User</SelectItem>
								</SelectContent>
							</Select>
						</div>

						<div className="space-y-2">
							<Label>Available Users</Label>
							<ScrollArea className="h-[200px] rounded-md border p-2">
								{filteredAvailableUsers.length > 0 ? (
									<div className="space-y-2">
										{filteredAvailableUsers.map((user) => (
											<div
												key={user.id}
												className="flex items-center justify-between rounded-md p-2 hover:bg-muted"
											>
												<div className="flex items-center gap-2">
													<Avatar className="h-8 w-8">
														<AvatarImage
															src={user.avatar ?? '/placeholder.svg'}
															alt={user.name}
														/>
														<AvatarFallback>{user.name.charAt(0)}</AvatarFallback>
													</Avatar>
													<div>
														<div className="font-medium">{user.name}</div>
														<div className="text-sm text-muted-foreground">{user.email}</div>
													</div>
												</div>
												<Button
													variant="ghost"
													size="icon"
													onClick={() => {
														if (selectedUsers.includes(user.id)) {
															setSelectedUsers(selectedUsers.filter((id) => id !== user.id));
														} else {
															setSelectedUsers([...selectedUsers, user.id]);
														}
													}}
												>
													{selectedUsers.includes(user.id) ? (
														<Check className="h-4 w-4 text-primary" />
													) : (
														<Plus className="h-4 w-4" />
													)}
												</Button>
											</div>
										))}
									</div>
								) : (
									<div className="flex h-full items-center justify-center text-muted-foreground">No users found</div>
								)}
							</ScrollArea>

							{selectedUsers.length > 0 && (
								<div className="mt-2 flex flex-wrap gap-2">
									<Label className="w-full text-sm">Selected Users:</Label>
									{selectedUsers.map((userId) => {
										const user = availableUsers.find((u) => u.id === userId);
										return user ? (
											<Badge
												key={userId}
												variant="secondary"
												className="flex items-center gap-1"
											>
												{user.name}
												<Button
													variant="ghost"
													size="icon"
													className="ml-1 h-4 w-4 p-0"
													onClick={() => setSelectedUsers(selectedUsers.filter((id) => id !== userId))}
												>
													<X className="h-3 w-3" />
												</Button>
											</Badge>
										) : null;
									})}
								</div>
							)}
						</div>
					</div>
					<DialogFooter>
						<Button
							variant="outline"
							onClick={() => setShowAddUserDialog(false)}
						>
							Cancel
						</Button>
						<Button
							onClick={handleAddUsers}
							disabled={selectedUsers.length === 0}
						>
							Add Selected Users
						</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>
		</div>
	);
}
