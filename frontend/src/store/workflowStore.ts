import { create } from 'zustand';
import {
  type Node,
  type Edge,
  type OnNodesChange,
  type OnEdgesChange,
  type OnConnect,
  applyNodeChanges,
  applyEdgeChanges,
  addEdge,
  type Connection,
} from '@xyflow/react';
import type { WorkflowNodeData } from '../types';

interface WorkflowState {
  workflowId: string | null;
  workflowName: string;
  nodes: Node<WorkflowNodeData>[];
  edges: Edge[];
  selectedNodeId: string | null;

  setWorkflowId: (id: string | null) => void;
  setWorkflowName: (name: string) => void;
  setNodes: (nodes: Node<WorkflowNodeData>[]) => void;
  setEdges: (edges: Edge[]) => void;
  onNodesChange: OnNodesChange<Node<WorkflowNodeData>>;
  onEdgesChange: OnEdgesChange;
  onConnect: OnConnect;
  addNode: (node: Node<WorkflowNodeData>) => void;
  updateNodeData: (nodeId: string, data: Partial<WorkflowNodeData>) => void;
  removeNode: (nodeId: string) => void;
  selectNode: (nodeId: string | null) => void;
  getSelectedNode: () => Node<WorkflowNodeData> | undefined;
  resetWorkflow: () => void;
}

const defaultNodes: Node<WorkflowNodeData>[] = [
  {
    id: 'input-1',
    type: 'inputNode',
    position: { x: 250, y: 50 },
    data: {
      nodeType: 'INPUT',
      label: '输入',
      config: { inputType: 'text', placeholder: '请输入文本...' },
    },
  },
  {
    id: 'llm-1',
    type: 'llmNode',
    position: { x: 250, y: 200 },
    data: {
      nodeType: 'LLM',
      label: '通义千问',
      providerType: 'QWEN',
      config: {
        providerType: 'QWEN',
        model: 'qwen-plus',
        temperature: 0.7,
        maxTokens: 2048,
        systemPrompt: '',
        stream: true,
      },
    },
  },
  {
    id: 'audio-1',
    type: 'audioNode',
    position: { x: 250, y: 380 },
    data: {
      nodeType: 'AUDIO',
      label: '超拟人音频合成',
      providerType: 'MINIMAX',
      config: {
        providerType: 'MINIMAX',
        voiceId: 'male-qn-qingse',
        speed: 1.0,
        outputFormat: 'mp3',
      },
    },
  },
  {
    id: 'end-1',
    type: 'endNode',
    position: { x: 250, y: 540 },
    data: {
      nodeType: 'END',
      label: '输出',
      config: { outputType: 'both' },
    },
  },
];

const defaultEdges: Edge[] = [
  { id: 'e-input-llm', source: 'input-1', target: 'llm-1', animated: true },
  { id: 'e-llm-audio', source: 'llm-1', target: 'audio-1', animated: true },
  { id: 'e-audio-end', source: 'audio-1', target: 'end-1', animated: true },
];

export const useWorkflowStore = create<WorkflowState>((set, get) => ({
  workflowId: null,
  workflowName: 'qoder5',
  nodes: defaultNodes,
  edges: defaultEdges,
  selectedNodeId: null,

  setWorkflowId: (id) => set({ workflowId: id }),
  setWorkflowName: (name) => set({ workflowName: name }),
  setNodes: (nodes) => set({ nodes }),
  setEdges: (edges) => set({ edges }),

  onNodesChange: (changes) =>
    set((state) => ({
      nodes: applyNodeChanges(changes, state.nodes),
    })),

  onEdgesChange: (changes) =>
    set((state) => ({
      edges: applyEdgeChanges(changes, state.edges),
    })),

  onConnect: (connection: Connection) =>
    set((state) => ({
      edges: addEdge(
        { ...connection, animated: true },
        state.edges,
      ),
    })),

  addNode: (node) =>
    set((state) => ({
      nodes: [...state.nodes, node],
    })),

  updateNodeData: (nodeId, data) =>
    set((state) => ({
      nodes: state.nodes.map((node) =>
        node.id === nodeId
          ? { ...node, data: { ...node.data, ...data } }
          : node,
      ),
    })),

  removeNode: (nodeId) =>
    set((state) => ({
      nodes: state.nodes.filter((n) => n.id !== nodeId),
      edges: state.edges.filter((e) => e.source !== nodeId && e.target !== nodeId),
      selectedNodeId: state.selectedNodeId === nodeId ? null : state.selectedNodeId,
    })),

  selectNode: (nodeId) => set({ selectedNodeId: nodeId }),

  getSelectedNode: () => {
    const state = get();
    return state.nodes.find((n) => n.id === state.selectedNodeId);
  },

  resetWorkflow: () =>
    set({
      workflowId: null,
      workflowName: '',
      nodes: [],
      edges: [],
      selectedNodeId: null,
    }),
}));
