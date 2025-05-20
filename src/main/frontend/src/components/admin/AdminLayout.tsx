'use client';

import { useUser } from '@/Contexts';
import { UserxRole } from '@/generated-skeleton-api';
import { DashboardRoute } from '@/routes';
import { ArrowLeft, Network, Shield, Users } from 'lucide-react';
import { type ReactNode, useState } from 'react';
import { Link } from 'react-router-dom';
import {
	Alert,
	AlertDescription,
	Card,
	CardContent,
	CardDescription,
	CardHeader,
	CardTitle,
	Tabs,
	TabsContent,
	TabsList,
	TabsTrigger,
} from '../ui';
import { UserTable } from '../user';
import NetworkDetail from './NetworkDetails';
import NetworkList from './NetworkList';

type TAdminLayoutProps = {
	children?: ReactNode;
};

export default function AdminLayout({ children }: TAdminLayoutProps) {
	const { getCurrentUser } = useUser();
	const currentUser = getCurrentUser();

	const [activeTab, setActiveTab] = useState('networks');

	return (
		<div className="space-y-6">
			<div className="flex items-center gap-2">
				<Link
					className="mr-2 h-5 w-5"
					to={DashboardRoute.url}
				>
					<ArrowLeft className="h-5 w-5" />
				</Link>
				<Shield className="h-5 w-5 text-destructive" />
				<h1 className="text-2xl font-bold">System Administration</h1>
			</div>

			<Alert
				variant="destructive"
				className="bg-destructive/10 border-destructive/20"
			>
				<AlertDescription className="text-destructive">
					These settings are only visible to system administrators. Changes made here affect the entire system.
				</AlertDescription>
			</Alert>

			<Tabs
				value={activeTab}
				onValueChange={setActiveTab}
				className="w-full"
			>
				<TabsList className="mb-8 grid w-full grid-cols-3">
					<TabsTrigger value="networks">
						<Network className="mr-2 h-4 w-4" />
						Networks & Clusters
					</TabsTrigger>
					{currentUser.roles?.includes(UserxRole.SYSTEM_ADMIN) && (
						<TabsTrigger value="users">
							<Users className="mr-2 h-4 w-4" />
							User Management
						</TabsTrigger>
					)}
				</TabsList>

				<TabsContent value="networks">
					<NetworkManagement />
				</TabsContent>

				{currentUser.roles?.includes(UserxRole.SYSTEM_ADMIN) && (
					<TabsContent value="users">
						<UserTable />
					</TabsContent>
				)}
				{children}
			</Tabs>
		</div>
	);
}

function NetworkManagement() {
	const [selectedNetwork, setSelectedNetwork] = useState<string | null>(null);

	return (
		<div className="grid gap-6 md:grid-cols-5">
			<Card className="md:col-span-2">
				<CardHeader>
					<CardTitle>Networks</CardTitle>
					<CardDescription>Manage audio networks</CardDescription>
				</CardHeader>
				<CardContent>
					<NetworkList
						onNetworkSelect={setSelectedNetwork}
						selectedNetwork={selectedNetwork}
					/>
				</CardContent>
			</Card>

			<Card className="md:col-span-3">
				<CardHeader>
					<CardTitle>Network Details</CardTitle>
					<CardDescription>
						{selectedNetwork ? 'Edit network configuration' : 'Select a network or create a new one'}
					</CardDescription>
				</CardHeader>
				<CardContent>
					{selectedNetwork ? (
						<NetworkDetail networkId={selectedNetwork} />
					) : (
						<p className="text-muted-foreground">Select a network from the list or create a new one.</p>
					)}
				</CardContent>
			</Card>
		</div>
	);
}
