public class Lab2Graph {

    public static void main(String[] args) {
        System.out.println("   Реализация графа и алгоритмов для работы с ним  ");
        System.out.println("__________________________________________________\n");

        showGraph();
        showAlgorithmsDijkstra();
    }

    private static void showGraph() {
        //Построение неориетированного графа
        Graph<String> undirectedGraph = new Graph<>(false);
        undirectedGraph.addEdge("A", "B", 3);
        undirectedGraph.addEdge("A", "C", 1);
        undirectedGraph.addEdge("B", "D", 7);
        undirectedGraph.addEdge("B", "E", 3);
        undirectedGraph.addEdge("C", "F", 6);
        undirectedGraph.addEdge("D", "G", 1);
        undirectedGraph.addEdge("E", "H", 5);

        System.out.println("Неориентированный граф:");
        undirectedGraph.showStructure();
        System.out.println("Смежные с вершиной A: " + undirectedGraph.getAdjacent("A"));
        System.out.println("Смежные с вершиной B: " + undirectedGraph.getAdjacent("B"));
        System.out.println("Смежные с вершиной D: " + undirectedGraph.getAdjacent("D"));

        System.out.println("\nАлгоритмы обхода графа");
        undirectedGraph.dfs("A");
        undirectedGraph.bfs("A");


        Graph<String> directedGraph = new Graph<>(true);
        directedGraph.addEdge("A", "B", 4);
        directedGraph.addEdge("A", "C", 5);
        directedGraph.addEdge("B", "D", 2);
        directedGraph.addEdge("C", "E", 2);
        directedGraph.addEdge("D", "F", 1);
        directedGraph.addEdge("E", "F", 8);
        directedGraph.addEdge("F", "G", 1);

        System.out.println("\nОриентированный граф:");
        directedGraph.showStructure();

        System.out.println("\nАлгоритмы обхода графа");
        directedGraph.dfs("A");
        directedGraph.bfs("A");
    }

    private static void showAlgorithmsDijkstra() {
        System.out.println("\nРеализация алгоритма Дейкстры для неориентированного графа: ");

        Graph<String> graph = new Graph<>(false);

        //Cоздание графа
        graph.addEdge("A", "B", 4);
        graph.addEdge("A", "C", 9);
        graph.addEdge("B", "C", 1);
        graph.addEdge("B", "D", 5);
        graph.addEdge("C", "D", 8);
        graph.addEdge("C", "E", 10);
        graph.addEdge("D", "E", 3);
        graph.addEdge("D", "F", 3);
        graph.addEdge("E", "F", 1);
        graph.addEdge("E", "G", 4);
        graph.addEdge("F", "G", 3);

        graph.showStructure();

        System.out.println("\nИтоги работы алгоритма Дейкстры:");
        System.out.println("Кратчайший путь A --> F: " + graph.findShortestPath("A", "F"));
        System.out.println("Длина пути: " + graph.getShortestLength("A", "F"));

        System.out.println("Кратчайший путь B --> G: " + graph.findShortestPath("B", "G"));
        System.out.println("Длина пути: " + graph.getShortestLength("B", "G"));
    }


    static class Graph<V> {
        private final MyHashMap<V, Vertex<V>> vertices;
        private final boolean isDirected;

        public Graph(boolean isDirected) {
            this.vertices = new MyHashMap<>();
            this.isDirected = isDirected;
        }


        public void addVertex(V v) {
            if (v == null) throw new IllegalArgumentException("Вершина быть null не может");
            if (!vertices.containsKey(v)) {
                vertices.put(v, new Vertex<>(v));
            }
        }

        public void addEdge(V from, V to, int weight) {
            if (from == null || to == null) throw new IllegalArgumentException("Вершины быть null не могут");
            if (weight < 0) throw new IllegalArgumentException("Вес не должен быть отрицательным");

            addVertex(from);
            addVertex(to);

            Vertex<V> fromVertex = vertices.get(from);
            Vertex<V> toVertex = vertices.get(to);

            fromVertex.addEdge(toVertex, weight);

            if (!isDirected) {
                toVertex.addEdge(fromVertex, weight);
            }
        }

        public void removeEdge(V from, V to) {
            if (from == null || to == null) throw new IllegalArgumentException("Вершины быть null не могут");

            Vertex<V> fromVertex = vertices.get(from);
            Vertex<V> toVertex = vertices.get(to);

            if (fromVertex != null) fromVertex.removeEdge(toVertex);
            if (!isDirected && toVertex != null) toVertex.removeEdge(fromVertex);
        }


        public void removeVertex(V v) {
            if (v == null) throw new IllegalArgumentException("Вершина быть null не может");

            Vertex<V> vertexToRemove = vertices.get(v);
            if (vertexToRemove == null) return;

            MyList<Vertex<V>> allVertices = vertices.values();
            for (int i = 0; i < allVertices.size(); i++) {
                allVertices.get(i).removeEdgesTo(vertexToRemove);
            }

            vertices.remove(v);
        }


        public MyList<V> getAdjacent(V v) {
            if (v == null) throw new IllegalArgumentException("Вершина быть null не может");

            Vertex<V> vertex = vertices.get(v);
            MyList<V> adjacent = new MyList<>();
            if (vertex == null) return adjacent;

            MyList<Edge<V>> edges = vertex.getEdges();
            for (int i = 0; i < edges.size(); i++) {
                adjacent.add(edges.get(i).getTo().getValue());
            }
            return adjacent;
        }

        public void dfs(V start) {
            if (start == null) throw new IllegalArgumentException("Стартовая вершина не может быть null");

            Vertex<V> startVertex = vertices.get(start);
            if (startVertex == null) {
                System.out.println("Вершина " + start + " была не найдена");
                return;
            }

            MyStack<Vertex<V>> dfsStack = new MyStack<>();
            MyHashMap<Vertex<V>, Boolean> visited = new MyHashMap<>();

            dfsStack.push(startVertex);
            visited.put(startVertex, true);

            System.out.print("Алгоритм DFS: ");
            while (!dfsStack.isEmpty()) {
                Vertex<V> current = dfsStack.pop();
                System.out.print(current.getValue() + " ");

                MyList<Edge<V>> edges = current.getEdges();
                for (int i = edges.size() - 1; i >= 0; i--) {
                    Vertex<V> neighbor = edges.get(i).getTo();
                    if (!visited.containsKey(neighbor)) {
                        visited.put(neighbor, true);
                        dfsStack.push(neighbor);
                    }
                }
            }
            System.out.println();
        }

        public void bfs(V start) {
            if (start == null) throw new IllegalArgumentException("Стартовая вершина не может быть null");

            Vertex<V> startVertex = vertices.get(start);
            if (startVertex == null) {
                System.out.println("Вершина " + start + " была не найдена");
                return;
            }

            MyQueue<Vertex<V>> bfsQueue = new MyQueue<>();
            MyHashMap<Vertex<V>, Boolean> visited = new MyHashMap<>();

            bfsQueue.enqueue(startVertex);
            visited.put(startVertex, true);

            System.out.print("Алгоритм BFS: ");
            while (!bfsQueue.isEmpty()) {
                Vertex<V> current = bfsQueue.dequeue();
                System.out.print(current.getValue() + " ");

                MyList<Edge<V>> edges = current.getEdges();
                for (int i = 0; i < edges.size(); i++) {
                    Vertex<V> neighbor = edges.get(i).getTo();
                    if (!visited.containsKey(neighbor)) {
                        visited.put(neighbor, true);
                        bfsQueue.enqueue(neighbor);
                    }
                }
            }
            System.out.println();
        }

       //Реализация алгоритма Дейкстра
        public MyList<V> findShortestPath(V start, V end) {
            if (start == null || end == null) throw new IllegalArgumentException("Вершины не могут быть null");

            Vertex<V> startVertex = vertices.get(start);
            Vertex<V> endVertex = vertices.get(end);
            if (startVertex == null || endVertex == null) return new MyList<>();

            MyHashMap<Vertex<V>, Integer> distances = new MyHashMap<>();
            MyHashMap<Vertex<V>, Vertex<V>> previous = new MyHashMap<>();
            MyPriorityQueue<Vertex<V>> queue = new MyPriorityQueue<>();

            MyList<Vertex<V>> allVertices = vertices.values();
            for (int i = 0; i < allVertices.size(); i++) {
                Vertex<V> vertex = allVertices.get(i);
                distances.put(vertex, vertex.equals(startVertex) ? 0 : Integer.MAX_VALUE);
                previous.put(vertex, null);
                queue.add(vertex, distances.get(vertex));
            }

            // Основной цикл алгоритма Дейкстры
            while (!queue.isEmpty()) {
                Vertex<V> current = queue.poll();
                if (current.equals(endVertex)) break;

                MyList<Edge<V>> edges = current.getEdges();
                for (int i = 0; i < edges.size(); i++) {
                    Edge<V> edge = edges.get(i);
                    Vertex<V> neighbor = edge.getTo();
                    int newDist = distances.get(current) + edge.getWeight();

                    if (newDist < distances.get(neighbor)) {
                        distances.put(neighbor, newDist);
                        previous.put(neighbor, current);
                        queue.updatePriority(neighbor, newDist);
                    }
                }
            }

            return buildPath(previous, endVertex);
        }

        private MyList<V> buildPath(MyHashMap<Vertex<V>, Vertex<V>> previous, Vertex<V> endVertex) {
            MyList<V> path = new MyList<>();
            Vertex<V> current = endVertex;

            while (current != null) {
                path.add(0, current.getValue());
                current = previous.get(current);
            }

            return path;
        }

        public int getShortestLength(V start, V end) {
            MyList<V> path = findShortestPath(start, end);
            if (path.isEmpty()) return -1;

            int distance = 0;
            for (int i = 0; i < path.size() - 1; i++) {
                Vertex<V> from = vertices.get(path.get(i));
                Vertex<V> to = vertices.get(path.get(i + 1));
                MyList<Edge<V>> edges = from.getEdges();
                for (int j = 0; j < edges.size(); j++) {
                    if (edges.get(j).getTo().equals(to)) {
                        distance += edges.get(j).getWeight();
                        break;
                    }
                }
            }
            return distance;
        }

        public void showStructure() {
            MyList<Vertex<V>> vertexList = vertices.values();
            for (int i = 0; i < vertexList.size(); i++) {
                Vertex<V> vertex = vertexList.get(i);
                System.out.print(vertex.getValue() + " --> ");
                MyList<Edge<V>> edges = vertex.getEdges();
                for (int j = 0; j < edges.size(); j++) {
                    Edge<V> edge = edges.get(j);
                    System.out.print(edge.getTo().getValue() + "(" + edge.getWeight() + ") ");
                }
                System.out.println();
            }
        }
    }

    static class Vertex<V> {
        private final V value;
        private final MyList<Edge<V>> edges;
        public Vertex(V value) { this.value = value; this.edges = new MyList<>(); }
        public V getValue() { return value; }
        public MyList<Edge<V>> getEdges() { return edges; }
        public void addEdge(Vertex<V> to, int weight) { edges.add(new Edge<>(this, to, weight)); }
        public void removeEdge(Vertex<V> to) {
            for (int i = 0; i < edges.size(); i++) {
                if (edges.get(i).getTo().equals(to)) { edges.remove(i); return; }
            }
        }
        public void removeEdgesTo(Vertex<V> vertex) {
            for (int i = edges.size() - 1; i >= 0; i--) {
                if (edges.get(i).getTo().equals(vertex)) edges.remove(i);
            }
        }
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Vertex<?> vertex = (Vertex<?>) obj;
            return value.equals(vertex.value);
        }
        @Override
        public int hashCode() { return value.hashCode(); }
    }

    static class Edge<V> {
        private final Vertex<V> from, to;
        private final int weight;
        public Edge(Vertex<V> from, Vertex<V> to, int weight) { this.from = from; this.to = to; this.weight = weight; }
        public Vertex<V> getFrom() { return from; }
        public Vertex<V> getTo() { return to; }
        public int getWeight() { return weight; }
    }

    static class MyList<T> {
        private Object[] elements = new Object[10];
        private int size = 0;
        public void add(T element) {
            if (size == elements.length) resize();
            elements[size++] = element;
        }
        public T get(int index) {
            if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
            return (T) elements[index];
        }
        public void remove(int index) {
            if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
            for (int i = index; i < size - 1; i++) elements[i] = elements[i + 1];
            elements[--size] = null;
        }
        public int size() { return size; }
        public boolean isEmpty() { return size == 0; }
        private void resize() {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) newElements[i] = elements[i];
            elements = newElements;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < size; i++) {
                if (i > 0) sb.append(", ");
                sb.append(elements[i]);
            }
            return sb.append("]").toString();
        }
        public void add(int index, T element) {
            if (index < 0 || index > size) throw new IndexOutOfBoundsException();
            if (size == elements.length) resize();
            for (int i = size; i > index; i--) elements[i] = elements[i - 1];
            elements[index] = element;
            size++;
        }
    }

    static class MyHashMap<K, V> {
        private Entry<K, V>[] table = new Entry[16];
        private int size = 0;
        static class Entry<K, V> { K key; V value; Entry<K, V> next; Entry(K key, V value) { this.key = key; this.value = value; } }

        public void put(K key, V value) {
            if (key == null) return;
            int index = Math.abs(key.hashCode()) % table.length;
            Entry<K, V> entry = table[index], prev = null;
            while (entry != null) {
                if (entry.key.equals(key)) { entry.value = value; return; }
                prev = entry; entry = entry.next;
            }
            Entry<K, V> newEntry = new Entry<>(key, value);
            if (prev == null) table[index] = newEntry;
            else prev.next = newEntry;
            size++;
        }

        public V get(K key) {
            if (key == null) return null;
            int index = Math.abs(key.hashCode()) % table.length;
            Entry<K, V> entry = table[index];
            while (entry != null) {
                if (entry.key.equals(key)) return entry.value;
                entry = entry.next;
            }
            return null;
        }

        public boolean containsKey(K key) { return get(key) != null; }
        public void remove(K key) {
            if (key == null) return;
            int index = Math.abs(key.hashCode()) % table.length;
            Entry<K, V> entry = table[index], prev = null;
            while (entry != null) {
                if (entry.key.equals(key)) {
                    if (prev == null) table[index] = entry.next;
                    else prev.next = entry.next;
                    size--; return;
                }
                prev = entry; entry = entry.next;
            }
        }

        public MyList<K> keySet() {
            MyList<K> keys = new MyList<>();
            for (int i = 0; i < table.length; i++) {
                Entry<K, V> current = table[i];
                while (current != null) { keys.add(current.key); current = current.next; }
            }
            return keys;
        }

        public MyList<V> values() {
            MyList<V> values = new MyList<>();
            for (int i = 0; i < table.length; i++) {
                Entry<K, V> current = table[i];
                while (current != null) { values.add(current.value); current = current.next; }
            }
            return values;
        }
        public int size() { return size; }
        public boolean isEmpty() { return size == 0; }
    }


    static class MyStack<T> {
        private final MyList<T> elements = new MyList<>();
        public void push(T element) { elements.add(element); }
        public T pop() {
            if (elements.isEmpty()) throw new RuntimeException("Stack empty");
            T element = elements.get(elements.size() - 1);
            elements.remove(elements.size() - 1);
            return element;
        }
        public boolean isEmpty() { return elements.isEmpty(); }
    }

    static class MyQueue<T> {
        private final MyList<T> elements = new MyList<>();
        public void enqueue(T element) { elements.add(element); }
        public T dequeue() {
            if (elements.isEmpty()) throw new RuntimeException("Queue empty");
            T element = elements.get(0);
            elements.remove(0);
            return element;
        }
        public boolean isEmpty() { return elements.isEmpty(); }
    }

    static class MyPriorityQueue<T> {
        private final MyList<QueueElement<T>> elements = new MyList<>();
        static class QueueElement<T> { T element; int priority; QueueElement(T element, int priority) { this.element = element; this.priority = priority; } }

        public void add(T element, int priority) { elements.add(new QueueElement<>(element, priority)); }
        public T poll() {
            if (elements.isEmpty()) return null;
            int minIndex = 0;
            for (int i = 1; i < elements.size(); i++) {
                if (elements.get(i).priority < elements.get(minIndex).priority) minIndex = i;
            }
            T element = elements.get(minIndex).element;
            elements.remove(minIndex);
            return element;
        }
        public void updatePriority(T element, int newPriority) {
            for (int i = 0; i < elements.size(); i++) {
                if (elements.get(i).element.equals(element)) {
                    elements.remove(i);
                    add(element, newPriority);
                    break;
                }
            }
        }
        public boolean isEmpty() { return elements.isEmpty(); }
    }
}