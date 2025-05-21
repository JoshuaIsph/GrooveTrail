import { Button, Dialog, DialogContent, DialogHeader, DialogTitle, Input, Label } from '@/components/ui';
import {
	AlertDialog,
	AlertDialogAction,
	AlertDialogCancel,
	AlertDialogContent,
	AlertDialogDescription,
	AlertDialogFooter,
	AlertDialogHeader,
	AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { AdminControllerApi, type UserxDTO } from '@/generated-skeleton-api';
import { LoaderCircle, Plus, Trash2, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { UserLine } from '../user/UserLine';

type TMembersSectionProps = {
	members: UserxDTO[];
	onAddMember: (userId: number) => Promise<void>;
	onRemoveMember: (userId: number) => Promise<void>;
};

export function MembersSection({ members, onAddMember, onRemoveMember }: TMembersSectionProps) {
	const [allUsers, setAllUsers] = useState<UserxDTO[]>([]);
	const [isLoading, setIsLoading] = useState(true);
	const [searchTerm, setSearchTerm] = useState('');
	const [isAddDialogOpen, setIsAddDialogOpen] = useState(false);
	const [userToDelete, setUserToDelete] = useState<UserxDTO | null>(null);

	useEffect(() => {
		const fetchUsers = async () => {
			try {
				const adminControllerApi = new AdminControllerApi();
				const userxData = await adminControllerApi.getAllUsers({ withCredentials: true });
				setAllUsers(userxData.data);
			} catch (error: any) {
				console.error('Error fetching users:', error);
			} finally {
				setIsLoading(false);
			}
		};
		void fetchUsers();
	}, []);

	const availableUsers = useMemo(() => {
		return allUsers.filter((user) => !members.some((m) => m.id === user.id));
	}, [allUsers, members]);

	const filteredAvailableUsers = useMemo(() => {
		return availableUsers.filter((user) => {
			const term = searchTerm.toLowerCase();
			return (
				// eslint-disable-next-line @typescript-eslint/prefer-nullish-coalescing
				user.username?.toLowerCase().includes(term) ||
				// eslint-disable-next-line @typescript-eslint/prefer-nullish-coalescing
				user.firstName?.toLowerCase().includes(term) ||
				user.lastName?.toLowerCase().includes(term)
			);
		});
	}, [availableUsers, searchTerm]);

	return (
		<div className="space-y-4">
			<div className="flex items-center justify-between">
				<Button onClick={() => setIsAddDialogOpen(true)}>
					<Plus />
					Add Member
				</Button>
			</div>

			{isLoading ? (
				<div className="flex items-center justify-center py-6">
					<LoaderCircle className="h-6 w-6 animate-spin text-muted-foreground" />
				</div>
			) : members.length === 0 ? (
				<div className="text-center text-muted-foreground">No members yet.</div>
			) : (
				<div className="overflow-hidden rounded-md">
					{members.map((user) => (
						<UserLine
							key={user.id}
							user={user}
							isMe={false}
							onDeleteUser={() => setUserToDelete(user)}
						/>
					))}
				</div>
			)}

			{/* Add Member Dialog */}
			<Dialog
				open={isAddDialogOpen}
				onOpenChange={setIsAddDialogOpen}
			>
				<DialogContent className="sm:max-w-[600px]">
					<DialogHeader>
						<DialogTitle>Select a user to add</DialogTitle>
					</DialogHeader>

					<div className="space-y-2">
						<Label htmlFor="user-search">Search Users</Label>
						<Input
							id="user-search"
							placeholder="Search by name or username"
							value={searchTerm}
							onChange={(e) => setSearchTerm(e.target.value)}
						/>
					</div>

					<div className="mt-4 max-h-[300px] space-y-2 overflow-y-auto">
						{filteredAvailableUsers.map((user) => (
							<div
								key={user.id}
								className="flex items-center justify-between rounded-md border p-2"
							>
								<div>
									<div className="font-medium">@{user.username}</div>
									<div className="text-sm text-muted-foreground">
										{user.firstName} {user.lastName}
									</div>
								</div>
								<Button
									size="sm"
									variant="outline"
									onClick={() => void onAddMember(user.id!).then(() => setIsAddDialogOpen(false))}
								>
									<Plus />
								</Button>
							</div>
						))}

						{filteredAvailableUsers.length === 0 && <div className="text-sm text-muted-foreground">No users found</div>}
					</div>
				</DialogContent>
			</Dialog>

			{/* Delete Member Dialog */}
			<AlertDialog
				open={!!userToDelete}
				onOpenChange={() => setUserToDelete(null)}
			>
				<AlertDialogContent>
					<AlertDialogHeader>
						<AlertDialogTitle>Remove Member</AlertDialogTitle>
						<AlertDialogDescription>
							Are you sure you want to remove @{userToDelete?.username} from this network?
						</AlertDialogDescription>
					</AlertDialogHeader>
					<AlertDialogFooter>
						<AlertDialogCancel>
							<X />
							Cancel
						</AlertDialogCancel>
						<AlertDialogAction
							onClick={() => {
								void onRemoveMember(userToDelete!.id!).then(() => setUserToDelete(null));
							}}
							className="bg-destructive text-destructive-foreground"
						>
							<Trash2 />
							Remove
						</AlertDialogAction>
					</AlertDialogFooter>
				</AlertDialogContent>
			</AlertDialog>
		</div>
	);
}
