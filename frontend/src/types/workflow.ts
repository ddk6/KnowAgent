import type { Node, Edge } from '@xyflow/react';
import type { WorkflowNodeData } from './node';

export interface Workflow {
  id: string;
  name: string;
  description?: string;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  version: number;
  nodes: Node<WorkflowNodeData>[];
  edges: Edge[];
  createdAt: string;
  updatedAt: string;
}

export interface WorkflowSummary {
  id: string;
  name: string;
  status: string;
  updatedAt: string;
}
